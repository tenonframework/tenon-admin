import { FolderIcon } from '@lucide/vue'

import type { NavGroup, NavSubItem } from '@/components/app-sidebar/types'
import type { MenuNode } from '@/services/api/auth.api'

import { iconComponents } from '@/constants/icon-options'

const iconMap: Record<string, any> = iconComponents

function mapMenuNode(node: MenuNode): NavSubItem {
  const children = node.children?.length ? node.children.map(mapMenuNode) : []
  return {
    title: node.name,
    url: node.route || undefined,
    icon: iconMap[node.icon || ''] || (node.children?.length ? FolderIcon : undefined),
    items: children.length ? children : undefined,
  }
}

/**
 * Converts the menu tree returned by /api/auth/me into sidebar navigation groups,
 * preserving every level of nesting (groups, submenus, and leaf pages).
 */
export function navGroupsFromMenus(menus: MenuNode[], title = 'System Management'): NavGroup[] {
  if (!menus.length)
    return []

  return [{ title, items: menus.map(mapMenuNode) }]
}
