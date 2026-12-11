import * as THREE from 'three'
import type { PlayerInfo, Position } from '../types'

export interface SceneCallbacks {
  onMove(x: number, z: number): void
  onAttack(name: string): void
}

interface OtherPlayer {
  group: THREE.Group
  target: THREE.Vector3
}

function makeLabel(text: string): THREE.Sprite {
  const canvas = document.createElement('canvas')
  const ctx = canvas.getContext('2d')!
  ctx.font = 'bold 48px sans-serif'
  const width = Math.ceil(ctx.measureText(text).width) + 16
  canvas.width = width
  canvas.height = 64
  const c = canvas.getContext('2d')!
  c.font = 'bold 48px sans-serif'
  c.fillStyle = '#ffffff'
  c.textBaseline = 'middle'
  c.fillText(text, 8, 32)

  const texture = new THREE.CanvasTexture(canvas)
  const material = new THREE.SpriteMaterial({ map: texture, depthTest: false })
  const sprite = new THREE.Sprite(material)
  sprite.scale.set((width / 64) * 1.1, 1.1, 1)
  sprite.position.y = 2.4
  return sprite
}

export class GameScene {
  private container: HTMLElement
  private callbacks: SceneCallbacks
  private renderer: THREE.WebGLRenderer
  private scene: THREE.Scene
  private camera: THREE.PerspectiveCamera
  private ground: THREE.Mesh
  private self: THREE.Group
  private selfTarget = new THREE.Vector3(2, 0, 0)
  private others = new Map<string, OtherPlayer>()
  private raycaster = new THREE.Raycaster()
  private pointer = new THREE.Vector2()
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
    this.camera.position.set(2, 14, 16)
    this.camera.lookAt(2, 0, 0)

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
    this.self.position.copy(this.selfTarget)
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

      // плавное движение своего персонажа к целевой позиции
      this.self.position.lerp(this.selfTarget, 0.15)

      // плавное движение остальных
      for (const other of this.others.values()) {
        other.group.position.lerp(other.target, 0.15)
      }

      // камера следует за персонажем
      const desired = new THREE.Vector3(
        this.selfTarget.x,
        14,
        this.selfTarget.z + 14,
      )
      this.camera.position.lerp(desired, 0.08)
      this.camera.lookAt(this.selfTarget.x, 1, this.selfTarget.z)

      this.renderer.render(this.scene, this.camera)
    }
    animate()
  }

  setSelf(pos: Position) {
    this.selfTarget.set(pos.x, pos.y ?? 0, pos.z)
  }

  setOthers(list: PlayerInfo[]) {
    const seen = new Set<string>()

    for (const info of list) {
      seen.add(info.name)
      let other = this.others.get(info.name)
      if (!other) {
        const group = this.createPlayerMesh(0xf87171, info.name)
        group.userData.playerName = info.name
        group.position.set(info.position.x, info.position.y, info.position.z)
        this.scene.add(group)
        other = { group, target: group.position.clone() }
        this.others.set(info.name, other)
      }
      other.target.set(info.position.x, info.position.y, info.position.z)
    }

    for (const [name, other] of this.others) {
      if (!seen.has(name)) {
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
    this.scene.traverse((obj) => {
      if (obj instanceof THREE.Mesh || obj instanceof THREE.Sprite) {
        obj.geometry.dispose()
        const mat = obj.material
        if (Array.isArray(mat)) mat.forEach((m) => m.dispose())
        else {
          const m = mat as THREE.MeshStandardMaterial & { map?: THREE.Texture }
          m.map?.dispose()
          m.dispose()
        }
      }
    })
    this.renderer.dispose()
    this.renderer.domElement.remove()
  }

  private createPlayerMesh(color: number, label?: string): THREE.Group {
    const group = new THREE.Group()
    const geo = new THREE.BoxGeometry(0.9, 1.8, 0.9)
    const mat = new THREE.MeshStandardMaterial({ color, roughness: 0.6 })
    const body = new THREE.Mesh(geo, mat)
    body.position.y = 0.9
    group.add(body)
    if (label) group.add(makeLabel(label))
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
