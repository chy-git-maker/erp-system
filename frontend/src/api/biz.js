import request from './request'

export const supplierApi = {
  page: (params) => request.get('/biz/supplier/page', { params }),
  getById: (id) => request.get(`/biz/supplier/${id}`),
  save: (data) => request.post('/biz/supplier', data),
  update: (data) => request.put('/biz/supplier', data),
  delete: (id) => request.delete(`/biz/supplier/${id}`)
}

export const customerApi = {
  page: (params) => request.get('/biz/customer/page', { params }),
  getById: (id) => request.get(`/biz/customer/${id}`),
  save: (data) => request.post('/biz/customer', data),
  update: (data) => request.put('/biz/customer', data),
  delete: (id) => request.delete(`/biz/customer/${id}`)
}

export const categoryApi = {
  tree: () => request.get('/biz/category/tree'),
  list: () => request.get('/biz/category/list'),
  save: (data) => request.post('/biz/category', data),
  update: (data) => request.put('/biz/category', data),
  delete: (id) => request.delete(`/biz/category/${id}`)
}

export const productApi = {
  page: (params) => request.get('/biz/product/page', { params }),
  list: (params) => request.get('/biz/product/list', { params }),
  getById: (id) => request.get(`/biz/product/${id}`),
  save: (data) => request.post('/biz/product', data),
  update: (data) => request.put('/biz/product', data),
  delete: (id) => request.delete(`/biz/product/${id}`)
}

export const warehouseApi = {
  page: (params) => request.get('/biz/warehouse/page', { params }),
  list: () => request.get('/biz/warehouse/list'),
  getById: (id) => request.get(`/biz/warehouse/${id}`),
  save: (data) => request.post('/biz/warehouse', data),
  update: (data) => request.put('/biz/warehouse', data),
  delete: (id) => request.delete(`/biz/warehouse/${id}`)
}

export const purchaseOrderApi = {
  page: (params) => request.get('/biz/purchase/order/page', { params }),
  getById: (id) => request.get(`/biz/purchase/order/${id}`),
  save: (data) => request.post('/biz/purchase/order', data),
  update: (data) => request.put('/biz/purchase/order', data),
  updateStatus: (id, status) => request.post('/biz/purchase/order/changeStatus', { id, status }),
  delete: (id) => request.delete(`/biz/purchase/order/${id}`)
}

export const salesOrderApi = {
  page: (params) => request.get('/biz/sales/order/page', { params }),
  getById: (id) => request.get(`/biz/sales/order/${id}`),
  save: (data) => request.post('/biz/sales/order', data),
  update: (data) => request.put('/biz/sales/order', data),
  updateStatus: (id, status) => request.post('/biz/sales/order/updateStatus', { id, status }),
  delete: (id) => request.delete(`/biz/sales/order/${id}`)
}

export const inventoryApi = {
  page: (params) => request.get('/biz/inventory/page', { params })
}

export const purchaseInboundApi = {
  page: (params) => request.get('/biz/purchase/inbound/page', { params }),
  getById: (id) => request.get(`/biz/purchase/inbound/${id}`),
  save: (data) => request.post('/biz/purchase/inbound', data),
  update: (data) => request.put('/biz/purchase/inbound', data),
  delete: (id) => request.delete(`/biz/purchase/inbound/${id}`)
}

export const purchasePaymentApi = {
  page: (params) => request.get('/biz/purchase/payment/page', { params }),
  getById: (id) => request.get(`/biz/purchase/payment/${id}`),
  save: (data) => request.post('/biz/purchase/payment', data),
  update: (data) => request.put('/biz/purchase/payment', data),
  delete: (id) => request.delete(`/biz/purchase/payment/${id}`)
}

export const salesOutboundApi = {
  page: (params) => request.get('/biz/sales/outbound/page', { params }),
  getById: (id) => request.get(`/biz/sales/outbound/${id}`),
  save: (data) => request.post('/biz/sales/outbound', data),
  update: (data) => request.put('/biz/sales/outbound', data),
  delete: (id) => request.delete(`/biz/sales/outbound/${id}`)
}

export const salesReceiptApi = {
  page: (params) => request.get('/biz/sales/receipt/page', { params }),
  getById: (id) => request.get(`/biz/sales/receipt/${id}`),
  save: (data) => request.post('/biz/sales/receipt', data),
  update: (data) => request.put('/biz/sales/receipt', data),
  delete: (id) => request.delete(`/biz/sales/receipt/${id}`)
}

export const inventoryLogApi = {
  page: (params) => request.get('/biz/inventory/log/page', { params })
}

export const transferOrderApi = {
  page: (params) => request.get('/biz/inventory/transfer/page', { params }),
  getById: (id) => request.get(`/biz/inventory/transfer/${id}`),
  save: (data) => request.post('/biz/inventory/transfer', data),
  update: (data) => request.put('/biz/inventory/transfer', data),
  delete: (id) => request.delete(`/biz/inventory/transfer/${id}`)
}

export const productTrackingApi = {
  page: (params) => request.get('/biz/inventory/tracking/page', { params })
}

export const fundAccountApi = {
  page: (params) => request.get('/biz/fund/account/page', { params }),
  list: () => request.get('/biz/fund/account/list'),
  getById: (id) => request.get(`/biz/fund/account/${id}`),
  save: (data) => request.post('/biz/fund/account', data),
  update: (data) => request.put('/biz/fund/account', data),
  delete: (id) => request.delete(`/biz/fund/account/${id}`)
}

export const fundFlowApi = {
  page: (params) => request.get('/biz/fund/flow/page', { params }),
  rebuild: () => request.post('/biz/fund/flow/rebuild')
}

export const fundTransferApi = {
  page: (params) => request.get('/biz/fund/transfer/page', { params }),
  getById: (id) => request.get(`/biz/fund/transfer/${id}`),
  save: (data) => request.post('/biz/fund/transfer', data),
  update: (data) => request.put('/biz/fund/transfer', data),
  delete: (id) => request.delete(`/biz/fund/transfer/${id}`)
}

export const reconciliationApi = {
  page: (params) => request.get('/biz/fund/reconciliation/page', { params }),
  getById: (id) => request.get(`/biz/fund/reconciliation/${id}`),
  save: (data) => request.post('/biz/fund/reconciliation', data),
  update: (data) => request.put('/biz/fund/reconciliation', data),
  delete: (id) => request.delete(`/biz/fund/reconciliation/${id}`)
}
