export const LIGHT_CHART_COLORS = {
  textColor: 'rgba(0, 0, 0, 0.9)',
  placeholderColor: 'rgba(0, 0, 0, 0.35)',
  borderColor: '#dcdcdc',
  containerColor: '#fff'
}

export const DARK_CHART_COLORS = {
  textColor: 'rgba(255, 255, 255, 0.9)',
  placeholderColor: 'rgba(255, 255, 255, 0.35)',
  borderColor: '#5e5e5e',
  containerColor: '#242424'
}

// /** 图表颜色 */
export function getChartListColor(): Array<string> {
  const res = [
    '#0052d9',
    '#0594fa',
    '#00a870',
    '#ebb105',
    '#ed7b2f',
    '#e34d59',
    '#ed49b4',
    '#834ec2'
  ]
  return res
}
