import { api } from './api.js'

export const money = value => Number(value).toLocaleString('es-CO', { style: 'currency', currency: 'COP' })
export const date = value => new Date(value).toLocaleString('es-CO', { dateStyle: 'short', timeStyle: 'short' })
export const states = {
    AVAILABLE: 'Disponible', RESERVED: 'Reservado', BLOCKED: 'Bloqueado',
    PENDING: 'Pendiente', IN_PROGRESS: 'En producción', READY: 'Listo',
    COMPLETED: 'Completado', CANCELLED: 'Cancelado', PAID: 'Pagado'
}

export function el(tag, ...children) {
    const node = document.createElement(tag)
    node.append(...children.filter(child => child != null))
    return node
}

export function link(path, ...children) {
    const a = el('a', ...children)
    a.href = '#' + path
    return a
}

export function button(label, action, disabled = false) {
    const b = el('button', label)
    b.type = 'button'
    b.disabled = disabled
    b.addEventListener('click', async () => {
        try {
            const result = action()
            if (result instanceof Promise) {
                b.disabled = true
                try { await result }
                finally { b.disabled = false }
            }
        } catch (error) { alert(error.message) }
    })
    return b
}

export function select(label, options) {
    const input = el('select')
    input.setAttribute('aria-label', label)
    for (const [value, text] of options) input.add(new Option(text, value))
    return input
}

// Cada lista mantiene sus filtros y descarta respuestas de búsquedas anteriores.
export function listing(parent, path, render, filters = {}, sort = '') {
    const controls = el('div')
    const grid = el('div')
    grid.className = 'grid'
    const pager = el('div')
    controls.className = pager.className = 'row'
    parent.append(controls, grid, pager)
    let page = 0
    let revision = 0
    let timer
    for (const [key, options] of Object.entries(filters)) {
        const input = typeof options === 'string' ? el('input') : select(key === 'categoryId' ? 'Categoría' : 'Estado', options)
        if (input.tagName === 'INPUT') {
            input.type = 'search'
            input.placeholder = options
            input.setAttribute('aria-label', options)
        }
        input.name = key
        controls.append(input)
        input.addEventListener('input', () => {
            revision++
            clearTimeout(timer)
            timer = setTimeout(() => load(0), input.type === 'search' ? 220 : 0)
        })
    }
    async function load(next = page) {
        const request = ++revision
        const query = new URLSearchParams({ page: next, size: 10 })
        if (sort) query.set('sort', sort)
        for (const input of controls.children) if (input.value) query.set(input.name, input.value)
        grid.textContent = 'Buscando…'
        pager.replaceChildren()
        try {
            const data = await api(path + '?' + query)
            if (request !== revision) return
            const rows = data.content ?? data
            if (!rows.length && next) return load(next - 1)
            page = next
            grid.replaceChildren(...rows.map(row => render(row, () => load())))
            if (!rows.length) grid.textContent = 'Sin resultados'
            if (data.totalPages > 1) pager.append(
                button('Anterior', () => load(page - 1), !page),
                data.totalElements + ' registros · Página ' + (page + 1) + ' de ' + data.totalPages,
                button('Siguiente', () => load(page + 1), page + 1 >= data.totalPages))
        } catch (error) {
            if (request === revision) grid.textContent = error.message
        }
    }
    load()
    return () => load(0)
}
