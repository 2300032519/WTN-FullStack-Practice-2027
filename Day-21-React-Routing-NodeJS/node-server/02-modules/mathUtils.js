// A module is a file. "export" decides what other files can use.
export function total(numbers) {
  return numbers.reduce((sum, n) => sum + n, 0)
}

export function average(numbers) {
  return numbers.length === 0 ? 0 : total(numbers) / numbers.length
}

export const PASS_MARK = 35
