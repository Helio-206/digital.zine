// Backend roles (LEITOR/ADMIN/EDITOR, Portuguese domain values) mapped to the
// lowercase English role names the rest of the frontend already uses.
const ROLE_MAP = { LEITOR: 'reader', ADMIN: 'admin', EDITOR: 'editor' }

export const mapRole = (backendRole) => ROLE_MAP[backendRole] || 'reader'
