import test from 'node:test'
import assert from 'node:assert/strict'
import {append, checkoutItems} from './src/cart.ts'

const line = {bakeryId:1, productVariantId:3, price:5000, name:'Mini', quantity:1}
test('Combina presentaciones iguales', () => {
    assert.deepEqual(append([line], line), [{...line, quantity:2}])
})
test('Impide mezclar reposterías', () => {
    assert.throws(() => append([line], {...line, bakeryId:2}))
})
test('El checkout excluye precios y nombres locales', () => {
    assert.deepEqual(checkoutItems([line]), [{productVariantId:3, quantity:1}])
})
