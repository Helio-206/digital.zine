const ROLE_MAP: Record<string, string> = {
  LEITOR: 'reader',
  ADMIN: 'admin',
  EDITOR: 'editor',
}

export function mapRole(backendRole: string): string {
  return ROLE_MAP[backendRole] || backendRole
}
