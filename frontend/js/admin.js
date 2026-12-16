import { api, all } from './api.js'
import { el, link, button, states, listing, date, money } from './ui.js'
import { edit, options } from './forms.js'
import { ingredient, recipe, slot } from './production.js'
import { orders } from './customer.js'

const titles = {
    bakeries: 'Mis reposterías', categories: 'Categorías', sizes: 'Tamaños',
    products: 'Productos', variants: 'Variantes', ingredients: 'Inventario',
    recipes: 'Recetas', 'availability-slots': 'Disponibilidad', orders: 'Pedidos y facturas'
}
const fields = {
    bakeries: 'name phone address? logo? description?', categories: 'name', sizes: 'name weight',
    products: 'name categoryId description? imageUrl?', variants: 'name recipeId sizeId? weight units price'
}
const production = { ingredients: ingredient, recipes: recipe, 'availability-slots': slot }
const modules = [...Object.keys(production), 'orders']

export async function admin(parent, [, id, page, child]) {
    if (!id) return manage(parent, 'bakeries', 'bakeries')
    const root = 'bakeries/' + id
    const base = 'admin/' + id
    const bakery = await api(root)
    const nav = el('nav', link('admin', 'Mis reposterías'), link(base, 'Resumen'))
    for (const key of ['categories', 'products', 'sizes', ...modules]) {
        const a = link(base + '/' + key, titles[key])
        if (page === key) a.setAttribute('aria-current', 'page')
        nav.append(a)
    }
    parent.append(el('small', bakery.name), nav)
    if (!page) {
        const grid = el('div')
        grid.className = 'grid'
        parent.append(el('h1', 'Resumen de producción'), grid)
        await Promise.all(modules.map(async key => {
            const count = el('h2', '…')
            grid.append(link(base + '/' + key, el('article', titles[key], count, 'Ver módulo →')))
            try { count.textContent = (await api(root + '/' + key + '?size=1')).totalElements }
            catch (e) { count.textContent = e.message }
        }))
        return
    }
    if (page === 'orders') return orders(parent, child, id)
    if (!Object.hasOwn(titles, page) || page === 'bakeries') throw Error('Sección desconocida')
    const path = root + (page === 'variants' ? '/products/' + child : '') + '/' + page
    return manage(parent, page, path, root, base)
}

function summary(key, row) {
    switch (key) {
        case 'ingredients': return 'Stock ' + row.stock + (row.measurementUnit === 'GRAMS' ?
            ' g' : ' unidades · ' + row.gramsPerUnit + ' g/unidad')
        case 'recipes': return row.details.length + ' ingredientes · Merma ' + row.wastePercentage + '%'
        case 'availability-slots': return date(row.startDatetime) + ' — ' + date(row.endDatetime)
        case 'sizes': return row.weight + ' g'
        case 'variants': return row.units + ' ud. · ' + money(row.price) +
            (row.sizeId ? ' · Tamaño #' + row.sizeId : ' · ' + row.weight + ' g')
        default: return row.description
    }
}

async function manage(parent, key, path, root, base) {
    const choices = {}
    const filters = {}
    if (['ingredients', 'recipes', 'products', 'bakeries'].includes(key)) filters.name = 'Buscar por nombre'
    if (key === 'products') {
        const categories = await all(root + '/categories')
        choices.categoryId = options(categories)
        filters.categoryId = options(categories, 'Todas las categorías')
    }
    if (key === 'variants') {
        choices.recipeId = options(await all(root + '/recipes?active=true'))
        choices.sizeId = options(await all(root + '/sizes?active=true'), 'Peso directo')
    }
    const remove = key === 'categories' || key === 'availability-slots'
    if (!remove) filters.active = [['', 'Todos los estados'], ['true', 'Activos'], ['false', 'Inactivos']]
    if (key === 'availability-slots') filters.status = [['', 'Todos los horarios'],
        ...['AVAILABLE', 'RESERVED', 'BLOCKED'].map(s => [s, states[s]])]

    function open(row, refresh) {
        if (production[key]) return production[key](parent, path, row, refresh)
        const editor = edit(parent, titles[key], path, fields[key], row, refresh, choices)
        if (key === 'variants') {
            const { sizeId, weight } = editor.elements
            const update = () => { weight.parentElement.hidden = weight.disabled = Boolean(sizeId.value) }
            sizeId.addEventListener('change', update)
            update()
        }
    }
    parent.append(el('h1', titles[key]), button('+ Nuevo registro', () => open({}, reload)))
    const reload = listing(parent, path, (row, refresh) => {
        const card = el('article', el('small', '#' + row.id), el('h2', row.name || states[row.status]),
            el('p', summary(key, row)))
        if (!remove) card.append(el('p', row.active ? 'Activo' : 'Inactivo'))
        if (key === 'products') card.append(el('p', link(base + '/variants/' + row.id, 'Variantes →')))
        if (key === 'bakeries') card.append(el('p', link('admin/' + row.id, 'Administrar →')))
        if (row.status !== 'RESERVED') {
            card.append(button('Editar', () => open(row, refresh)),
                button(remove ? 'Eliminar' : row.active ? 'Desactivar' : 'Activar', async () => {
                    if (remove && !confirm('¿Eliminar este registro?')) return
                    const suffix = remove ? '' : row.active ? '/deactivate' : '/activate'
                    await api(path + '/' + row.id + suffix, remove ? 'DELETE' : 'PATCH')
                    await refresh()
                }))
        }
        return card
    }, filters, production[key] ? 'id,desc' : '')
}
