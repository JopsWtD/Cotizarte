export const session = () => JSON.parse(sessionStorage.getItem('session') || 'null')
export const isAdmin = () => session()?.user.role === 'BAKERY_ADMIN'

export async function api(path, method = 'GET', body) {
    const token = session()?.token
    const headers = { Accept: 'application/json' }
    if (body) headers['Content-Type'] = 'application/json'
    if (token && !path.startsWith('auth/')) headers.Authorization = 'Bearer ' + token

    const response = await fetch('http://localhost:8080/api/' + path, {
        method, headers, body: JSON.stringify(body)
    })
    if (response.status === 401 && headers.Authorization && token === session()?.token)
        window.dispatchEvent(new Event('expired'))

    if (response.status === 204) return
    const result = await response.json().catch(() => null)
    if (!response.ok || result?.status === false) {
        const fields = result?.data?.errors?.map(e => e.field + ': ' + e.errorMessage)
        throw Error(fields?.join(' · ') || result?.message ||
            (response.status === 403 ? 'No tienes permisos para esta operación' : 'Error HTTP ' + response.status))
    }
    return result?.data
}

export async function all(path) {
    const rows = []
    for (let page = 0; ; page++) {
        const data = await api(path + (path.includes('?') ? '&' : '?') + 'size=100&page=' + page)
        if (Array.isArray(data)) return data
        rows.push(...data.content)
        if (data.last || page + 1 >= data.totalPages || !data.content.length) return rows
    }
}
