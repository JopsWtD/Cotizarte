import { api, all, isAdmin } from './api.js'
import { el, button, listing, link, money } from './ui.js'
import { add } from './cart.js'

function photo(url) {
    const fallback = el('div', '🧁')
    fallback.className = 'photo'
    if (!/^https?:\/\//i.test(url)) return fallback
    const img = el('img')
    img.alt = ''
    img.loading = 'lazy'
    img.referrerPolicy = 'no-referrer'
    img.addEventListener('error', () => img.replaceWith(fallback))
    img.src = url
    return img
}

export async function market(parent, [page, id]) {
    if (page === 'product') {
        const { product, variants } = await api('catalog/products/' + id)
        parent.append(link('shop/' + product.bakeryId, '← Volver al catálogo'),
            el('h1', product.name), photo(product.imageUrl), el('p', product.description))
        if (!variants.length) parent.append('Sin presentaciones disponibles')
        for (const v of variants) {
            const article = el('article', el('b', v.name), ' · ' + v.units + ' ud.',
                v.weight ? ' · ' + v.weight + ' g' : '', el('h2', money(v.price)))
            if (!isAdmin()) article.append(button('Añadir al carrito', () => add(product, v)))
            parent.append(article)
        }
        return
    }
    let path = 'catalog/bakeries'
    const shop = page === 'shop'
    const filters = { name: shop ? 'Buscar productos' : 'Buscar reposterías' }
    if (shop) {
        path += '/' + id
        const [bakery, categories] = await Promise.all([api(path), all(path + '/categories')])
        parent.append(link('market', '← Reposterías'), el('h1', bakery.name), el('p', bakery.description))
        filters.categoryId = [['', 'Todas las categorías'], ...categories.map(c => [c.id, c.name])]
        path += '/products'
    } else {
        const hero = el('section', el('small', 'COTIZARTE  /  CATÁLOGO LOCAL'), el('h1', 'Reposterías'),
            el('p', 'Encuentra tu próximo postre y elige el horario de entrega.'))
        hero.className = 'hero'
        parent.append(hero)
    }
    listing(parent, path, row => link((shop ? 'product/' : 'shop/') + row.id,
        el('article', photo(row.imageUrl || row.logo), el('h2', row.name), el('p', row.description),
            shop ? 'Ver presentaciones →' : 'Explorar catálogo →')), filters)
}
