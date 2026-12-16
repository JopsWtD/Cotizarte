import { all } from './api.js'
import { edit, options } from './forms.js'
import { el, button, select } from './ui.js'

const units = [['GRAMS', 'Gramos'], ['UNIT', 'Unidades']]

export function ingredient(parent, path, row, refresh) {
    const editor = edit(parent, 'Ingrediente', path, 'name measurementUnit gramsPerUnit stock',
        { stock: 0, ...row }, refresh, { measurementUnit: units }, body => {
            body.measurementUnit = unit.value
            if (unit.value === 'GRAMS') body.gramsPerUnit = null
        })
    const { measurementUnit: unit, gramsPerUnit: grams } = editor.elements
    editor.elements.namedItem('name').maxLength = 100
    unit.disabled = grams.readOnly = Boolean(row.id)
    function update() {
        grams.parentElement.hidden = grams.disabled = unit.value === 'GRAMS'
    }
    unit.addEventListener('change', update)
    update()
}

export async function recipe(parent, path, row, refresh) {
    const ingredients = await all(path.replace(/recipes$/, 'ingredients?active=true'))
    const choices = options(ingredients.map(i => ({
        id: i.id, name: i.name + (i.measurementUnit === 'GRAMS' ? ' (g)' : ' (unidades)')
    })))
    if (!parent.isConnected) return
    const lines = el('section')
    const editor = edit(parent, 'Receta', path, 'name wastePercentage',
        { wastePercentage: 0, ...row }, refresh, {}, body => {
            body.details = Array.from(lines.children, line => ({
                ingredientId: Number(line.querySelector('select').value),
                quantity: Number(line.querySelector('input').value)
            }))
            if (new Set(body.details.map(d => d.ingredientId)).size !== body.details.length)
                throw Error('Selecciona ingredientes distintos y cantidades positivas.')
        })
    editor.elements.namedItem('name').maxLength = 150
    const plus = button('+ Ingrediente', () => add())
    editor.querySelector('output').before(el('h3', 'Ingredientes'), lines, plus)

    function update() {
        plus.disabled = lines.childElementCount >= 100
        for (const remove of lines.querySelectorAll('button')) remove.disabled = lines.childElementCount === 1
    }
    function add(detail = {}) {
        const item = select('Ingrediente', choices)
        item.required = true
        if (detail.ingredientId) {
            if (!ingredients.some(i => i.id === detail.ingredientId))
                item.add(new Option('No disponible #' + detail.ingredientId, detail.ingredientId))
            item.value = detail.ingredientId
        }
        const amount = el('input')
        Object.assign(amount, { type: 'number', required: true, min: 0.0001,
            step: 0.0001, max: 999999.9999, value: detail.quantity ?? '' })
        amount.setAttribute('aria-label', 'Cantidad')
        const line = el('div', item, amount, button('Quitar', () => {
            line.remove()
            update()
        }))
        line.className = 'row'
        lines.append(line)
        update()
    }
    if (row.details?.length) row.details.forEach(add)
    else add()
}

export function slot(parent, path, row, refresh) {
    edit(parent, 'Horario', path, 'startDatetime endDatetime status', row, refresh,
        { status: [['AVAILABLE', 'Disponible'], ['BLOCKED', 'Bloqueado']] }, body => {
            if (body.startDatetime >= body.endDatetime) throw Error('La hora final debe ser posterior al inicio.')
        })
}
