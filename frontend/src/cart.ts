export interface Line {
    bakeryId: number
    productVariantId: number
    name: string
    price: number
    quantity: number
}

export function append(rows: Line[], item: Line): Line[] {
    if (rows.some(row => row.bakeryId !== item.bakeryId))
        throw Error('Solo puedes pedir en una repostería a la vez.')
    const current = rows.find(row => row.productVariantId === item.productVariantId)
    if (!current) return [...rows, item]
    return rows.map(row => row === current
        ? {...row, quantity: Math.min(1000, row.quantity + item.quantity)} : row)
}

export function checkoutItems(rows: Line[]) {
    return rows.map(({productVariantId, quantity}) => ({productVariantId, quantity}))
}
