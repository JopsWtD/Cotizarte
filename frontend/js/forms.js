import { el, select, button } from './ui.js'
import { api } from './api.js'

const labels = {
    email: 'Correo', password: 'Contraseña', firstName: 'Nombre', middleName: 'Segundo nombre',
    surname: 'Apellido', secondSurname: 'Segundo apellido', phone: 'Teléfono', name: 'Nombre',
    logo: 'URL del logo', address: 'Dirección', description: 'Descripción', imageUrl: 'URL de imagen',
    categoryId: 'Categoría', recipeId: 'Receta activa', sizeId: 'Tamaño', weight: 'Peso en gramos',
    price: 'Precio en COP', units: 'Unidades', rawAddress: 'Dirección completa', alias: 'Alias',
    landmark: 'Referencia', addressId: 'Dirección', availabilitySlotId: 'Horario',
    currentPassword: 'Contraseña actual', newPassword: 'Nueva contraseña',
    measurementUnit: 'Unidad', gramsPerUnit: 'Gramos por unidad', stock: 'Stock disponible',
    wastePercentage: 'Merma (%)', startDatetime: 'Inicio', endDatetime: 'Fin', status: 'Estado'
}
const numbers = {
    weight: [0.01, 0.01, 99999999.99], price: [0.01, 0.01, 9999999999.99],
    units: [1, 1, 2147483647], gramsPerUnit: [0.01, 0.01, 9999.99],
    stock: [0, 0.0001, 999999.9999], wastePercentage: [0, 0.01, 20]
}

// El sufijo ? identifica campos opcionales.
export function form(fields, save, initial = {}, choices = {}, caption = 'Guardar') {
    const node = el('form')
    for (const field of fields.split(' ')) {
        const key = field.replace('?', '')
        const input = choices[key] ? select(labels[key], choices[key]) : el('input')
        input.name = key
        input.required = !field.endsWith('?')
        if (numbers[key]) {
            input.type = 'number'
            const [min, step, max] = numbers[key]
            Object.assign(input, { min, step, max })
        } else if (/password/i.test(key)) {
            input.type = 'password'
            input.minLength = 8
        } else if (key === 'email') input.type = 'email'
        else if (key.endsWith('Datetime')) input.type = 'datetime-local'
        if (initial[key] != null) input.value = input.type === 'datetime-local' ?
            initial[key].slice(0, 16) : initial[key]
        node.append(el('label', labels[key] + (input.required ? ' *' : ''), input))
    }
    const error = el('output')
    error.setAttribute('role', 'alert')
    const submit = el('button', caption)
    node.append(error, submit)
    node.addEventListener('submit', async event => {
        event.preventDefault()
        if (submit.disabled) return
        const body = {}
        for (const [key, raw] of new FormData(node)) {
            const value = /password/i.test(key) ? raw : raw.trim()
            body[key] = !value ? null : numbers[key] || key.endsWith('Id') ? Number(value) : value
        }
        submit.disabled = true
        error.textContent = ''
        try { await save(body) }
        catch (e) { error.textContent = e.message }
        finally { submit.disabled = false }
    })
    return node
}

export function options(rows, placeholder = 'Seleccionar') {
    return [['', placeholder], ...rows.map(row => [row.id, row.name])]
}

export function edit(parent, title, path, fields, row, refresh, choices = {}, prepare) {
    const dialog = el('dialog')
    const editor = form(fields, async body => {
        if (prepare) prepare(body)
        await api(row.id ? path + '/' + row.id : path, row.id ? 'PUT' : 'POST', body)
        dialog.close()
        await refresh()
    }, row, choices)
    dialog.append(el('h2', title), editor, button('Cancelar', () => dialog.close()))
    dialog.addEventListener('close', () => dialog.remove())
    parent.append(dialog)
    dialog.showModal()
    return editor
}
