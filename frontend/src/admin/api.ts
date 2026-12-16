export type Page<T> = {content:T[]; number:number;size:number;totalElements:number;totalPages:number;first:boolean;last:boolean};
export type Ingredient = {id:number;bakeryId:number;name:string;measurementUnit:'GRAMS'|'UNIT';gramsPerUnit:number|null;stock:number;active:boolean};
export type RecipeDetail = {ingredientId:number;quantity:number};
export type Recipe = {id:number;bakeryId:number;name:string;wastePercentage:number;active:boolean;createdAt:string;updatedAt:string;details:RecipeDetail[]};
export type SlotStatus = 'AVAILABLE'|'RESERVED'|'BLOCKED';
export type Slot = {id:number;bakeryId:number;startDatetime:string;endDatetime:string;status:SlotStatus};
export type OrderStatus = 'PENDING'|'IN_PROGRESS'|'READY'|'COMPLETED'|'CANCELLED';
export type OrderDetail = {id:number;productVariantId:number;unitPrice:number;quantity:number;unitsPerVariant:number;finalWeight:number;subtotal:number};
export type Order = {id:number;customerId:number;bakeryId:number;addressId:number;availabilitySlotId:number;status:OrderStatus;totalAmount:number;deliveryAddress:string;createdAt:string;updatedAt:string;details:OrderDetail[]};
export type Invoice = {id:number;orderId:number;bakeryId:number;invoiceNumber:string;totalAmount:number;paymentStatus:'PENDING'|'PAID'|'CANCELLED';issuedAt:string;paidAt:string|null;details:{id:number;description:string;quantity:number;unitPrice:number;subtotal:number}[]};
export type AdminApi = ReturnType<typeof createAdminApi>;
export function createAdminApi(baseUrl:string, token:string, bakeryId:number) {
  const base = baseUrl.replace(/\/$/, '');
  const root = `/api/bakeries/${bakeryId}`;
  async function request<T>(path:string,method='GET',body?:unknown):Promise<T>{
    const res=await fetch(base+path,{method,headers:{Authorization:`Bearer ${token}`,Accept:'application/json',...(body!==undefined?{'Content-Type':'application/json'}:{})},...(body!==undefined?{body:JSON.stringify(body)}:{})});
    if(res.status===401) window.dispatchEvent(new Event("expired"));
    const raw=await res.text(); let payload:any; try{payload=raw?JSON.parse(raw):null;}catch{payload=null;}
    if(!res.ok || payload?.status===false){
      const fields=payload?.data?.errors?.map((e:{field:string;errorMessage:string})=>`${e.field}: ${e.errorMessage}`).join('; ');
      throw new Error(fields || payload?.message || (res.status===401?'Sesión no válida. Vuelve a iniciar sesión.':res.status===403?'No tienes permisos para esta repostería.':`Error HTTP ${res.status}`));
    }
    return (payload && 'data' in payload?payload.data:payload) as T;
  }
  function list<T>(entity:string,page=0,filters:Record<string,string>={},size=10){const q=new URLSearchParams({page:String(page),size:String(size),sort:'id,desc'});Object.entries(filters).forEach(([k,v])=>{if(v!=='')q.set(k,v)});return request<Page<T>>(`${root}/${entity}?${q}`);}
  return {list, get:<T>(entity:string,id:number)=>request<T>(`${root}/${entity}/${id}`),create:<T>(entity:string,body:unknown)=>request<T>(`${root}/${entity}`,'POST',body),update:<T>(entity:string,id:number,body:unknown)=>request<T>(`${root}/${entity}/${id}`,'PUT',body),remove:(entity:string,id:number)=>request<void>(`${root}/${entity}/${id}`,'DELETE'),activate:(entity:string,id:number,active:boolean)=>request<void>(`${root}/${entity}/${id}/${active?'activate':'deactivate'}`,'PATCH'),orderStatus:(id:number,status:OrderStatus)=>request<Order>(`${root}/orders/${id}/status`,'PATCH',{status}),invoice:(id:number)=>request<Invoice>(`/api/orders/${id}/invoice`),markPaid:(id:number)=>request<Invoice>(`${root}/orders/${id}/invoice/pay`,'PATCH')};
}
