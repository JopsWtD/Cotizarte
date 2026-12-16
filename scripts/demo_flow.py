"""Run against a disposable local CotizArte database only."""
import json
import os
import secrets
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timedelta
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def call(path, token=None, body=None, method=None, expected=200):
    headers = {'Content-Type': 'application/json'}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    req = Request(f"http://127.0.0.1:{int(os.getenv('COTIZARTE_TEST_PORT', '8080'))}/api/" + path,
                  json.dumps(body).encode() if body is not None else None,
                  headers, method=method)
    try:
        response = urlopen(req, timeout=20)
    except HTTPError as error:
        response = error
    with response:
        payload = json.load(response)
        if response.status != expected:
            raise AssertionError((path, response.status, payload.get('message')))
        return payload.get('data')


def account(role):
    login = dict(email=secrets.token_hex(10)+'@example.com', password=secrets.token_urlsafe(18))
    call(role, body=dict(login, firstName='Ana', surname='Demo', phone='3001234567'), expected=201)
    return call('auth/login', body=login)['token']


def run():
    call('users/me', expected=401)
    admin, other, customer = map(account, ['bakery-admins', 'bakery-admins', 'customers'])
    bakery = call('bakeries', admin, dict(name='Limonero', phone='3001234567'), expected=201)
    root = f"bakeries/{bakery['id']}/"
    call(root+'ingredients', other, expected=403)
    call('users', admin, expected=403)

    def create(resource, **data):
        return call(root+resource, admin, data, expected=201)['id']

    category = create('categories', name='Tortas')
    call(root+'categories', admin, dict(name='Tortas'), expected=409)
    size = create('sizes', name='Mini', weight=90)
    ingredient = dict(name='Harina', measurementUnit='GRAMS', stock=100)
    iid = create('ingredients', **ingredient)
    recipe = create('recipes', name='Base', wastePercentage=10,
                    details=[dict(ingredientId=iid, quantity=100)])
    product = create('products', categoryId=category, name='Limón')
    variants = f'products/{product}/variants'
    variant = dict(name='Mini', sizeId=size, recipeId=recipe, price=8000, units=1)
    vid = create(variants, **variant)
    assert call(f'catalog/products/{product}')['variants'][0]['id'] == vid
    address = call('customers/me/addresses', customer, dict(rawAddress='Calle 1 # 2-3'), expected=201)
    start = datetime.now().replace(microsecond=0) + timedelta(days=2)
    slot = create('availability-slots', startDatetime=start.isoformat(),
                  endDatetime=(start+timedelta(hours=1)).isoformat(), status='AVAILABLE')
    body = dict(addressId=address['id'], availabilitySlotId=slot,
                items=[dict(productVariantId=vid, quantity=2)])
    call(root+'orders', customer, body, expected=409)
    assert call(root+f'availability-slots/{slot}', admin)['status'] == 'AVAILABLE'
    body['items'][0]['quantity'] = 1

    def checkout(_):
        try:
            return call(root+'orders', customer, body, expected=201)
        except AssertionError as exc:
            if exc.args[0][1] != 409:
                raise
            return None

    with ThreadPoolExecutor(2) as pool:
        order, = filter(None, pool.map(checkout, range(2)))
    path = f"orders/{order['id']}"
    call(path, other, expected=403)
    call(root+variants+'/'+str(vid), admin, dict(variant, price=9500), 'PUT')
    assert call(path, customer)['details'][0]['unitPrice'] == 8000
    stock = root+f'ingredients/{iid}'
    call(stock, admin, dict(ingredient, stock=99), 'PUT')
    status = root+path+'/status'
    call(status, admin, dict(status='IN_PROGRESS'), 'PATCH', 409)
    assert call(stock, admin)['stock'] == 99
    assert call(path, customer)['status'] == 'PENDING'
    call(stock, admin, ingredient, 'PUT')
    for state in ['IN_PROGRESS', 'READY', 'COMPLETED']:
        call(status, admin, dict(status=state), 'PATCH')
    assert call(stock, admin)['stock'] == 0
    call(root+path+'/invoice/pay', admin, method='PATCH')
    invoice = call(path+'/invoice', customer)
    assert invoice['paymentStatus'] == 'PAID' and invoice['totalAmount'] == 8000
    print('OK', path)


if __name__ == '__main__':
    run()
