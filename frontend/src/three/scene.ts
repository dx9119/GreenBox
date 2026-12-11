import * as THREE from 'three'
import type { PlayerGL, PlayerInfo } from '../types'
import { MovementModel } from '../game/MovementModel'
import { CameraConfig } from '../config/CameraConfig'

export interface SceneCallbacks {
  onMove(x: number, z: number): void
  onAttack(name: string): void
}

interface OtherPlayer {
  group: THREE.Group
  label: PlayerLabel
  movement: MovementModel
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

    const grid = new THREE.GridHelper(120, 120, 0x2f5d3a, 0x1f3f28)
    grid.position.y = 0.01
    this.scene.add(grid)

    // Свой персонаж
    this.self = this.createPlayerMesh(0x4ade80)
    this.selfLabel = new PlayerLabel()
    this.self.add(this.selfLabel.sprite)
    this.scene.add(this.self)

    // Обработчики ввода
    this.renderer.domElement.addEventListener('click', this.onClick)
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

      // Камера следует за ФАКТИЧЕСКОЙ позицией меша, а не за скачковым target
      if (this.selfMovement.initialized) {
        const focus = this.self.position
        this.camDesired.set(
          focus.x + CameraConfig.OFFSET_X,
          focus.y + CameraConfig.OFFSET_Y,
          focus.z + CameraConfig.OFFSET_Z,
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
  }

  setOthers(list: PlayerInfo[]) {
    const seen = new Set<string>()

    for (const info of list) {
      seen.add(info.name)
      let other = this.others.get(info.name)
      if (!other) {
        const group = this.createPlayerMesh(0xf87171)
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
    this.renderer.domElement.removeEventListener('click', this.onClick)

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

  private createPlayerMesh(color: number): THREE.Group {
    const group = new THREE.Group()
    const geo = new THREE.BoxGeometry(0.9, 1.8, 0.9)
    const mat = new THREE.MeshStandardMaterial({ color, roughness: 0.6 })
    const body = new THREE.Mesh(geo, mat)
    body.position.y = 0.9
    group.add(body)
    return group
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
        this.callbacks.onAttack(name)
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

  private onResize() {
    const width = this.container.clientWidth || window.innerWidth
    const height = this.container.clientHeight || window.innerHeight
    this.camera.aspect = width / height
    this.camera.updateProjectionMatrix()
    this.renderer.setSize(width, height)
  }
}
