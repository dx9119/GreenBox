import * as THREE from 'three'
import type { PlayerGL, PlayerInfo } from '../types'
import { MovementModel } from '../game/MovementModel'
import { CameraConfig } from '../config/CameraConfig'
import { CombatFxConfig } from '../config/CombatFxConfig'
import { PathConfig } from '../config/PathConfig'

export interface SceneCallbacks {
  onMove(x: number, z: number): void
  /**
   * Атака по врагу. Возвращает false, если выстрел заблокирован
   * (оружие на перезарядке) — визуальных эффектов не будет.
   */
  onAttack(name: string): boolean
}

interface OtherPlayer {
  group: THREE.Group
  label: PlayerLabel
  movement: MovementModel
}

/** Временный визуальный эффект (лазер, вспышка) с затуханием. */
interface Fx {
  obj: THREE.Mesh
  materials: THREE.MeshBasicMaterial[]
  age: number
  duration: number
}

/** Текстовый лейбл над головой (имя + HP), обновляемый на лету. */
class PlayerLabel {
  readonly sprite: THREE.Sprite
  private canvas: HTMLCanvasElement
  private ctx: CanvasRenderingContext2D
  private texture: THREE.CanvasTexture
  private lastText = ''

  constructor() {
    this.canvas = document.createElement('canvas')
    this.canvas.width = 512
    this.canvas.height = 128
    this.ctx = this.canvas.getContext('2d')!
    this.texture = new THREE.CanvasTexture(this.canvas)
    const material = new THREE.SpriteMaterial({
      map: this.texture,
      depthTest: false,
      transparent: true,
    })
    this.sprite = new THREE.Sprite(material)
    this.sprite.scale.set(4, 1, 1)
    this.sprite.position.y = 2.6
  }

  setText(text: string) {
    if (text === this.lastText) return
    this.lastText = text

    const { ctx, canvas } = this
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    ctx.font = 'bold 56px sans-serif'
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    ctx.lineWidth = 8
    ctx.strokeStyle = 'rgba(0, 0, 0, 0.8)'
    ctx.strokeText(text, canvas.width / 2, canvas.height / 2)
    ctx.fillStyle = '#ffffff'
    ctx.fillText(text, canvas.width / 2, canvas.height / 2)
    this.texture.needsUpdate = true
  }

  dispose() {
    this.texture.dispose()
    ;(this.sprite.material as THREE.SpriteMaterial).dispose()
  }
}

function labelFor(name: string, hp: number): string {
  return `${name} (${Math.max(0, Math.ceil(hp))}HP)`
}

export class GameScene {
  private container: HTMLElement
  private callbacks: SceneCallbacks
  private renderer: THREE.WebGLRenderer
  private scene: THREE.Scene
  private camera: THREE.PerspectiveCamera
  private ground: THREE.Mesh
  private self: THREE.Group
  private selfBody: THREE.Mesh
  private selfLabel: PlayerLabel
  private selfMovement = new MovementModel()
  private others = new Map<string, OtherPlayer>()
  private clock = new THREE.Clock()
  private raycaster = new THREE.Raycaster()
  private pointer = new THREE.Vector2()
  private camPosition = new THREE.Vector3()
  private camLookAt = new THREE.Vector3()
  private camDesired = new THREE.Vector3()
  private camFocus = new THREE.Vector3()
  private azimuth = 0
  private rotating = false
  private effects: Fx[] = []
  private attackAnim = 0
  private rangeRing: THREE.Mesh | null = null
  private attackRange: number | null = null
  /** Цель маршрута движения (для подсветки клеток). */
  private moveTarget: { x: number; z: number } | null = null
  /** Серверная (целая) позиция своего персонажа — начало маршрута. */
  private selfCell = { x: 0, z: 0 }
  private pathGeometry: THREE.PlaneGeometry
  private pathTiles: THREE.Mesh[] = []
  private pathKey = ''
  private raf = 0
  private resizeObserver: ResizeObserver
  private disposed = false

  constructor(container: HTMLElement, callbacks: SceneCallbacks) {
    this.container = container
    this.callbacks = callbacks

    const width = container.clientWidth || window.innerWidth
    const height = container.clientHeight || window.innerHeight

    this.renderer = new THREE.WebGLRenderer({ antialias: true })
    this.renderer.setSize(width, height)
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
    container.appendChild(this.renderer.domElement)

    this.scene = new THREE.Scene()
    this.scene.background = new THREE.Color(0x0b1410)
    this.scene.fog = new THREE.Fog(0x0b1410, 40, 90)

    this.camera = new THREE.PerspectiveCamera(60, width / height, 0.1, 200)
    this.camPosition.set(
      CameraConfig.OFFSET_X,
      CameraConfig.OFFSET_Y,
      CameraConfig.OFFSET_Z,
    )
    this.camLookAt.set(0, CameraConfig.LOOK_AT_HEIGHT, 0)
    this.camera.position.copy(this.camPosition)
    this.camera.lookAt(this.camLookAt)

    const ambient = new THREE.AmbientLight(0xffffff, 0.7)
    const dir = new THREE.DirectionalLight(0xffffff, 1.2)
    dir.position.set(10, 20, 5)
    this.scene.add(ambient, dir)

    // Земля
    const groundGeo = new THREE.PlaneGeometry(120, 120)
    const groundMat = new THREE.MeshStandardMaterial({
      color: 0x14281a,
      roughness: 1,
    })
    this.ground = new THREE.Mesh(groundGeo, groundMat)
    this.ground.rotation.x = -Math.PI / 2
    this.ground.userData.isGround = true
    this.scene.add(this.ground)

    // Сетка со сдвигом 0.5: линии — по границам клеток (полуцелые),
    // целые координаты бекенда — центры клеток, где стоит персонаж
    const grid = new THREE.GridHelper(120, 120, 0x2f5d3a, 0x1f3f28)
    grid.position.set(0.5, 0.01, 0.5)
    this.scene.add(grid)

    // Общая геометрия плиток подсветки маршрута (наложение цвета на клетки)
    this.pathGeometry = new THREE.PlaneGeometry(
      PathConfig.TILE_SIZE,
      PathConfig.TILE_SIZE,
    )
    this.pathGeometry.rotateX(-Math.PI / 2)

    // Свой персонаж
    const selfParts = this.createPlayerMesh(0x4ade80)
    this.self = selfParts.group
    this.selfBody = selfParts.body
    this.selfLabel = new PlayerLabel()
    this.self.add(this.selfLabel.sprite)
    this.scene.add(this.self)

    // Обработчики ввода
    this.renderer.domElement.addEventListener('click', this.onClick)
    this.renderer.domElement.addEventListener('pointerdown', this.onPointerDown)
    this.renderer.domElement.addEventListener('pointermove', this.onPointerMove)
    this.renderer.domElement.addEventListener('pointerup', this.onPointerUp)
    this.renderer.domElement.addEventListener('pointercancel', this.onPointerUp)
    this.renderer.domElement.addEventListener('contextmenu', this.onContextMenu)
    this.resizeObserver = new ResizeObserver(() => this.onResize())
    this.resizeObserver.observe(container)
  }

  start() {
    const animate = () => {
      if (this.disposed) return
      this.raf = requestAnimationFrame(animate)

      const dt = this.clock.getDelta()

      // Равномерное движение своего персонажа (скорость из характеристики speed)
      if (this.selfMovement.initialized) {
        const p = this.selfMovement.update(dt)
        this.self.position.set(p.x, p.y, p.z)
      }

      // Равномерное движение остальных
      for (const other of this.others.values()) {
        const p = other.movement.update(dt)
        other.group.position.set(p.x, p.y, p.z)
      }

      // Анимация атаки (отдача тела)
      if (this.attackAnim > 0) {
        this.attackAnim = Math.max(0, this.attackAnim - dt)
        const progress = 1 - this.attackAnim / CombatFxConfig.ATTACK_ANIM_S
        this.selfBody.rotation.x =
          -Math.sin(progress * Math.PI) * CombatFxConfig.RECOIL_ANGLE
      }

      // Затухание визуальных эффектов (лазер, вспышки)
      this.updateEffects(dt)

      // Кольцо радиуса атаки следует за своим персонажем
      if (this.rangeRing) {
        this.rangeRing.position.set(this.self.position.x, 0.02, this.self.position.z)
      }

      // Подсветка маршрута движения (пересборка при смене позиции/цели)
      this.rebuildPath()

      // Камера следует за ФАКТИЧЕСКОЙ позицией меша, а не за скачковым target
      if (this.selfMovement.initialized) {
        const focus = this.self.position
        const offset = CameraConfig.rotatedOffset(this.azimuth)
        this.camDesired.set(
          focus.x + offset.x,
          focus.y + CameraConfig.OFFSET_Y,
          focus.z + offset.z,
        )
        const alpha = CameraConfig.alpha(dt)
        this.camPosition.lerp(this.camDesired, alpha)
        this.camFocus.set(
          focus.x,
          focus.y + CameraConfig.LOOK_AT_HEIGHT,
          focus.z,
        )
        this.camLookAt.lerp(this.camFocus, alpha)
        this.camera.position.copy(this.camPosition)
        this.camera.lookAt(this.camLookAt)
      }

      this.renderer.render(this.scene, this.camera)
    }
    animate()
  }

  setSelf(player: PlayerGL) {
    this.selfMovement.setSpeed(player.speed)
    this.selfMovement.setTarget(
      player.position.x,
      player.position.y,
      player.position.z,
    )
    this.selfLabel.setText(labelFor(player.name, player.HP))
    this.selfCell.x = player.position.x
    this.selfCell.z = player.position.z
  }

  /** Цель маршрута движения; null — убрать подсветку. */
  setMoveTarget(target: { x: number; z: number } | null): void {
    this.moveTarget = target
    if (!target) {
      this.pathKey = ''
      this.hidePathTiles()
    }
  }

  /**
   * Маршрут по-осевыми шагами — как двигает сервер (обе оси за тик):
   * диагональ к цели, затем прямой остаток.
   */
  private static buildPath(
    from: { x: number; z: number },
    to: { x: number; z: number },
  ): { x: number; z: number }[] {
    const cells: { x: number; z: number }[] = []
    let x = from.x
    let z = from.z
    while ((x !== to.x || z !== to.z) && cells.length < PathConfig.MAX_CELLS) {
      if (x !== to.x) x += Math.sign(to.x - x)
      if (z !== to.z) z += Math.sign(to.z - z)
      cells.push({ x, z })
    }
    return cells
  }

  private rebuildPath(): void {
    const target = this.moveTarget
    if (!target) {
      if (this.pathKey !== '') {
        this.pathKey = ''
        this.hidePathTiles()
      }
      return
    }

    const key = `${this.selfCell.x},${this.selfCell.z}|${target.x},${target.z}`
    if (key === this.pathKey) return
    this.pathKey = key

    const cells = GameScene.buildPath(this.selfCell, target)
    this.ensurePathTiles(cells.length)
    const n = cells.length
    for (let i = 0; i < n; i++) {
      const tile = this.pathTiles[i]
      const mat = tile.material as THREE.MeshBasicMaterial
      if (i === n - 1) {
        // Клетка назначения — самая яркая
        mat.color.setHex(PathConfig.TARGET_COLOR)
        mat.opacity = PathConfig.TARGET_OPACITY
      } else {
        // Промежуточные — нейтральные, яркость растёт к цели
        mat.color.setHex(PathConfig.NEUTRAL_COLOR)
        mat.opacity = PathConfig.neutralOpacity(n > 1 ? i / (n - 1) : 1)
      }
      tile.position.set(cells[i].x, PathConfig.TILE_Y, cells[i].z)
      tile.visible = true
    }
    for (let i = n; i < this.pathTiles.length; i++) {
      this.pathTiles[i].visible = false
    }
  }

  private ensurePathTiles(count: number): void {
    while (this.pathTiles.length < count) {
      const material = new THREE.MeshBasicMaterial({
        transparent: true,
        opacity: 0,
        depthWrite: false,
        blending: THREE.AdditiveBlending,
      })
      const tile = new THREE.Mesh(this.pathGeometry, material)
      tile.visible = false
      this.scene.add(tile)
      this.pathTiles.push(tile)
    }
  }

  private hidePathTiles(): void {
    for (const tile of this.pathTiles) tile.visible = false
  }

  /**
   * Радиус поражения своего оружия (из личной инфо от бекенда).
   * Отрисовывает кольцо вокруг персонажа; null — убрать кольцо.
   */
  setAttackRange(distance: number | null): void {
    if (distance === this.attackRange) return
    this.attackRange = distance

    if (this.rangeRing) {
      this.scene.remove(this.rangeRing)
      this.rangeRing.geometry.dispose()
      ;(this.rangeRing.material as THREE.Material).dispose()
      this.rangeRing = null
    }
    if (distance == null || distance <= 0) return

    const geometry = new THREE.RingGeometry(
      Math.max(0.1, distance - 0.15),
      distance,
      96,
    )
    const material = new THREE.MeshBasicMaterial({
      color: 0x4ade80,
      transparent: true,
      opacity: 0.35,
      side: THREE.DoubleSide,
      depthWrite: false,
    })
    const ring = new THREE.Mesh(geometry, material)
    ring.rotation.x = -Math.PI / 2
    ring.position.set(this.self.position.x, 0.02, this.self.position.z)
    this.scene.add(ring)
    this.rangeRing = ring
  }

  setOthers(list: PlayerInfo[]) {    const seen = new Set<string>()

    for (const info of list) {
      seen.add(info.name)
      let other = this.others.get(info.name)
      if (!other) {
        const parts = this.createPlayerMesh(0xf87171)
        const group = parts.group
        group.userData.playerName = info.name
        group.position.set(info.position.x, info.position.y, info.position.z)

        const label = new PlayerLabel()
        group.add(label.sprite)

        const movement = new MovementModel()
        movement.setSpeed(info.speed)
        movement.setTarget(
          info.position.x,
          info.position.y,
          info.position.z,
        )

        this.scene.add(group)
        other = { group, label, movement }
        this.others.set(info.name, other)
      }
      other.movement.setSpeed(info.speed)
      other.movement.setTarget(
        info.position.x,
        info.position.y,
        info.position.z,
      )
      other.label.setText(labelFor(info.name, info.HP))
    }

    for (const [name, other] of this.others) {
      if (!seen.has(name)) {
        other.label.dispose()
        this.scene.remove(other.group)
        this.others.delete(name)
      }
    }
  }

  dispose() {
    this.disposed = true
    cancelAnimationFrame(this.raf)
    this.resizeObserver.disconnect()
    const canvas = this.renderer.domElement
    canvas.removeEventListener('click', this.onClick)
    canvas.removeEventListener('pointerdown', this.onPointerDown)
    canvas.removeEventListener('pointermove', this.onPointerMove)
    canvas.removeEventListener('pointerup', this.onPointerUp)
    canvas.removeEventListener('pointercancel', this.onPointerUp)
    canvas.removeEventListener('contextmenu', this.onContextMenu)

    for (const fx of this.effects) this.disposeFx(fx)
    this.effects.length = 0

    this.pathGeometry.dispose()
    for (const tile of this.pathTiles) {
      ;(tile.material as THREE.Material).dispose()
      this.scene.remove(tile)
    }
    this.pathTiles.length = 0

    this.selfLabel.dispose()
    for (const other of this.others.values()) other.label.dispose()

    this.scene.traverse((obj) => {
      if (obj instanceof THREE.Mesh) {
        obj.geometry.dispose()
        const mat = obj.material
        if (Array.isArray(mat)) mat.forEach((m) => m.dispose())
        else mat.dispose()
      }
    })
    this.renderer.dispose()
    this.renderer.domElement.remove()
  }

  private createPlayerMesh(color: number): {
    group: THREE.Group
    body: THREE.Mesh
  } {
    const group = new THREE.Group()
    const geo = new THREE.BoxGeometry(0.9, 1.8, 0.9)
    const mat = new THREE.MeshStandardMaterial({ color, roughness: 0.6 })
    const body = new THREE.Mesh(geo, mat)
    body.position.y = 0.9
    group.add(body)
    return { group, body }
  }

  private onClick = (event: MouseEvent) => {
    const rect = this.renderer.domElement.getBoundingClientRect()
    this.pointer.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
    this.pointer.y = -((event.clientY - rect.top) / rect.height) * 2 + 1

    this.raycaster.setFromCamera(this.pointer, this.camera)

    // сначала проверяем клики по другим игрокам
    const playerMeshes: THREE.Object3D[] = []
    for (const other of this.others.values()) playerMeshes.push(other.group)
    const playerHits = this.raycaster.intersectObjects(playerMeshes, true)
    if (playerHits.length > 0) {
      let obj: THREE.Object3D | null = playerHits[0].object
      while (obj && !obj.userData.playerName) obj = obj.parent
      const name = obj?.userData.playerName as string | undefined
      if (name) {
        const fired = this.callbacks.onAttack(name)
        if (fired) this.fireShotAt(name)
        return
      }
    }

    // иначе — перемещение по земле
    const groundHits = this.raycaster.intersectObject(this.ground)
    if (groundHits.length > 0) {
      const point = groundHits[0].point
      this.callbacks.onMove(Math.round(point.x), Math.round(point.z))
    }
  }

  /** Выстрел лазера по врагу + анимация атаки (по нажатию). */
  private fireShotAt(targetName: string) {
    const target = this.others.get(targetName)
    const from = new THREE.Vector3(
      this.self.position.x,
      this.self.position.y + CombatFxConfig.SHOT_HEIGHT,
      this.self.position.z,
    )
    const to = target
      ? new THREE.Vector3(
          target.group.position.x,
          target.group.position.y + CombatFxConfig.SHOT_HEIGHT,
          target.group.position.z,
        )
      : from.clone().add(new THREE.Vector3(0, 0, -1))

    this.spawnLaser(from, to)
    this.spawnMuzzleFlash(from)
    this.attackAnim = CombatFxConfig.ATTACK_ANIM_S
  }

  /** Луч от стрелка до цели: тонкий цилиндр, затухает за LASER_DURATION_S. */
  private spawnLaser(from: THREE.Vector3, to: THREE.Vector3) {
    const direction = to.clone().sub(from)
    const length = direction.length()
    if (length < 0.001) return

    const geometry = new THREE.CylinderGeometry(
      CombatFxConfig.LASER_RADIUS,
      CombatFxConfig.LASER_RADIUS,
      length,
      6,
      1,
      true,
    )
    const material = new THREE.MeshBasicMaterial({
      color: CombatFxConfig.LASER_COLOR,
      transparent: true,
      opacity: 0.95,
      depthWrite: false,
      blending: THREE.AdditiveBlending,
    })
    const mesh = new THREE.Mesh(geometry, material)
    mesh.position.copy(from).add(direction.multiplyScalar(0.5))
    mesh.quaternion.setFromUnitVectors(
      new THREE.Vector3(0, 1, 0),
      direction.normalize(),
    )
    this.scene.add(mesh)
    this.effects.push({
      obj: mesh,
      materials: [material],
      age: 0,
      duration: CombatFxConfig.LASER_DURATION_S,
    })
  }

  /** Вспышка у ствола при выстреле. */
  private spawnMuzzleFlash(at: THREE.Vector3) {
    const geometry = new THREE.SphereGeometry(CombatFxConfig.FLASH_RADIUS, 8, 8)
    const material = new THREE.MeshBasicMaterial({
      color: CombatFxConfig.LASER_COLOR,
      transparent: true,
      opacity: 0.9,
      depthWrite: false,
      blending: THREE.AdditiveBlending,
    })
    const mesh = new THREE.Mesh(geometry, material)
    mesh.position.copy(at)
    this.scene.add(mesh)
    this.effects.push({
      obj: mesh,
      materials: [material],
      age: 0,
      duration: CombatFxConfig.FLASH_DURATION_S,
    })
  }

  private updateEffects(dt: number) {
    for (let i = this.effects.length - 1; i >= 0; i--) {
      const fx = this.effects[i]
      fx.age += dt
      const k = 1 - fx.age / fx.duration
      if (k <= 0) {
        this.scene.remove(fx.obj)
        this.disposeFx(fx)
        this.effects.splice(i, 1)
        continue
      }
      for (const material of fx.materials) material.opacity = 0.95 * k * k
    }
  }

  private disposeFx(fx: Fx) {
    fx.obj.geometry.dispose()
    for (const material of fx.materials) material.dispose()
  }

  // --- Вращение камеры: зажатая ПКМ + движение мыши ---

  private onPointerDown = (event: PointerEvent) => {
    if (event.button === 2) {
      this.rotating = true
      this.renderer.domElement.setPointerCapture(event.pointerId)
    }
  }

  private onPointerMove = (event: PointerEvent) => {
    if (!this.rotating) return
    this.azimuth -= event.movementX * CameraConfig.ROTATION_SENSITIVITY
  }

  private onPointerUp = (event: PointerEvent) => {
    if (event.button === 2) this.rotating = false
  }

  private onContextMenu = (event: Event) => {
    event.preventDefault()
  }

  private onResize() {
    const width = this.container.clientWidth || window.innerWidth
    const height = this.container.clientHeight || window.innerHeight
    this.camera.aspect = width / height
    this.camera.updateProjectionMatrix()
    this.renderer.setSize(width, height)
  }
}
