/// <reference types="vite/client" />
import { useState, useEffect } from 'react';
import { createRoot } from 'react-dom/client';
import { api, Form, go, personal, session, useData } from './shared';
import { Manage, Editor } from './Manage';
import { Market, Cart, cart, Orders } from './Market';
import './style.css';
function logout() {
    sessionStorage.removeItem('session');
    sessionStorage.removeItem('cart');
    go('login');
    location.reload();
}
function Auth() {
    const [role, set] = useState('');
    return <section><h1>{role ? 'Crear cuenta' : 'Iniciar sesión'}</h1>
 <select aria-label="Tipo de acceso" value={role} onChange={e => set(e.target.value)}>
 <option value="">Ya tengo cuenta</option><option value="customers">Registro de cliente</option><option value="bakery-admins">Registro de administrador</option></select>
 <Form key={role} fields={(role ? personal : 'email') + ' password'} label={role ? 'Registrarme' : 'Entrar'} submit={async (body) => {
            if (role)
                await api(role, 'POST', body);
            const auth = await api('auth/login', 'POST', { email: body.email, password: body.password });
            sessionStorage.session = JSON.stringify(auth);
            go(auth.user.role === 'BAKERY_ADMIN' ? 'admin' : cart().length ? 'cart' : 'market');
            window.dispatchEvent(new Event('cart'));
        }}/></section>;
}
function Profile() {
    const user = useData('users/me');
    return <section><h1>Mi perfil</h1>{user && <Form fields={personal} initial={user} submit={async (body) => {
                await api('users/me', 'PUT', body);
                location.reload();
            }}/>}<h2>Cambiar contraseña</h2><Form fields="currentPassword newPassword" submit={async (b) => { await api('users/me/password', 'PATCH', b); logout(); }}/></section>;
}
function App() {
    const [, refresh] = useState(0);
    useEffect(() => {
        const update = () => refresh(n => n + 1);
        for (const event of ['hashchange', 'cart'])
            window.addEventListener(event, update);
        window.addEventListener('expired', logout);
        return () => {
            for (const event of ['hashchange', 'cart'])
                window.removeEventListener(event, update);
            window.removeEventListener('expired', logout);
        };
    }, []);
    const route = location.hash.slice(1).split('/');
    const [page, id] = route;
    const user = session()?.user;
    const admin = user?.role === 'BAKERY_ADMIN';
    const denied = <section>Tu cuenta no tiene acceso a esta sección.</section>;
    function content() {
        if (page === 'cart')
            return admin ? denied : <Cart />;
        if (['admin', 'profile', 'addresses', 'orders', 'login'].includes(page)) {
            if (!user)
                return <Auth />;
            if (page === 'profile' || page === 'login')
                return <Profile />;
            if (page === 'admin')
                return admin ? <Manage route={route} logout={logout}/> : denied;
            if (admin)
                return denied;
            return page === 'orders' ? <Orders id={id}/> : <Editor path="customers/me/addresses" title="Mis direcciones" fields="rawAddress alias? landmark?"/>;
        }
        return <Market route={route}/>;
    }
    return <><header className="top"><a href="#market">CotizArte</a>
 {admin ? <a href="#admin">Administrar</a> : <><a href="#cart">Carrito ({cart().reduce((n, r) => n + r.quantity, 0)})</a>
 {user && <><a href="#addresses">Direcciones</a><a href="#orders">Pedidos</a></>}</>}
 {user ? <><a href="#profile">Perfil</a><button onClick={logout}>Salir</button></> : <a href="#login">Ingresar o registrarme</a>}</header>
 <main className="portal" key={location.hash}>{content()}</main></>;
}
createRoot(document.getElementById('root')!).render(<App />);
