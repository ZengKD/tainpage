import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getOrderList, publishOrder, acceptOrder, getOrderDetail } from '@/api/order'

export const useOrderStore = defineStore('order', () => {
  const orders = ref([])
  const currentOrder = ref(null)
  const orderPage = ref({ total: 0, page: 1, size: 10 })

  const fetchOrders = async (params = {}) => {
    const res = await getOrderList(params)
    orders.value = res.data.list || []
    orderPage.value = {
      total: res.data.total || 0,
      page: res.data.page || 1,
      size: res.data.size || 10
    }
    return res
  }

  const createOrder = async (data) => {
    const res = await publishOrder(data)
    return res
  }

  const grabOrder = async (id) => {
    const res = await acceptOrder(id)
    return res
  }

  const fetchOrderDetail = async (id) => {
    const res = await getOrderDetail(id)
    currentOrder.value = res.data
    return res
  }

  const clearCurrentOrder = () => {
    currentOrder.value = null
  }

  return {
    orders,
    currentOrder,
    orderPage,
    fetchOrders,
    createOrder,
    grabOrder,
    fetchOrderDetail,
    clearCurrentOrder
  }
})