import { defineStore } from 'pinia'
import { ref } from 'vue'
import dayjs from 'dayjs'

// 全局日期状态，所有模块共用同一个选择的日期
export const useDateStore = defineStore('date', () => {
  const selectedDate = ref<string>(dayjs().format('YYYY-MM-DD'))

  function setDate(date: string) {
    selectedDate.value = date
  }

  return { selectedDate, setDate }
})
