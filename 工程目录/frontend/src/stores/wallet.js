import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getBalance, recharge, withdraw, getFlowList } from '@/api/wallet'

export const useWalletStore = defineStore('wallet', () => {
  const balance = ref(0)
  const frozenAmount = ref(0)
  const flows = ref([])
  const flowPage = ref({ total: 0, page: 1, size: 10 })

  const fetchBalance = async () => {
    const res = await getBalance()
    balance.value = res.data.balance || 0
    frozenAmount.value = res.data.frozenAmount || 0
    return res
  }

  const doRecharge = async (data) => {
    const res = await recharge(data)
    await fetchBalance()
    return res
  }

  const doWithdraw = async (data) => {
    const res = await withdraw(data)
    await fetchBalance()
    return res
  }

  const fetchFlows = async (params = {}) => {
    const res = await getFlowList(params)
    flows.value = res.data.list || []
    flowPage.value = {
      total: res.data.total || 0,
      page: res.data.page || 1,
      size: res.data.size || 10
    }
    return res
  }

  return {
    balance,
    frozenAmount,
    flows,
    flowPage,
    fetchBalance,
    doRecharge,
    doWithdraw,
    fetchFlows
  }
})