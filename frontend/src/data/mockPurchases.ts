interface Purchase {
  id: number
  readerId: number
  editionId: number
  date: Date
}

export const MOCK_PURCHASES: Purchase[] = [
  { id: 1, readerId: 1, editionId: 23, date: new Date('2026-06-01') },
  { id: 2, readerId: 2, editionId: 24, date: new Date('2026-06-10') },
]

let nextPurchaseId = MOCK_PURCHASES.length + 1

export const addPurchase = (readerId: number, editionId: number): Purchase | undefined => {
  const existing = MOCK_PURCHASES.find(p => p.readerId === readerId && p.editionId === editionId)
  if (existing) return existing
  const purchase: Purchase = { id: nextPurchaseId++, readerId, editionId, date: new Date() }
  MOCK_PURCHASES.push(purchase)
  return purchase
}

export const hasPurchased = (readerId: number, editionId: number): boolean => {
  return MOCK_PURCHASES.some(p => p.readerId === readerId && p.editionId === editionId)
}

export const getPurchasesByReader = (readerId: number): Purchase[] => {
  return MOCK_PURCHASES.filter(p => p.readerId === readerId)
}
