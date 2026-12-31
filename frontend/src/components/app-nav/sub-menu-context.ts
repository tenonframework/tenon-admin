import type { InjectionKey } from 'vue'

export interface SubMenuContext {
  translateTitle: (title: string) => string
  isRouteActive: (url?: string) => boolean
  isOpen: (key: string) => boolean
  setOpen: (key: string, open: boolean) => void
}

export const SUB_MENU_CONTEXT: InjectionKey<SubMenuContext> = Symbol('sub-menu-context')
