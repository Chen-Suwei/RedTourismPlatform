// src/utils/geo.js

/**
 * 计算两点之间的距离（Haversine公式）
 * @param {number} lat1 起点纬度
 * @param {number} lng1 起点经度
 * @param {number} lat2 终点纬度
 * @param {number} lng2 终点经度
 * @returns {number} 距离（公里）
 */
export const calculateDistance = (lat1, lng1, lat2, lng2) => {
    const R = 6371 // 地球半径（公里）

    const dLat = (lat2 - lat1) * Math.PI / 180
    const dLng = (lng2 - lng1) * Math.PI / 180

    const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
        Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
        Math.sin(dLng / 2) * Math.sin(dLng / 2)

    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

    return R * c
}

/**
 * 格式化距离显示
 * @param {number} distance 距离（公里）
 * @returns {string} 格式化后的距离
 */
export const formatDistance = (distance) => {
    if (distance === null || distance === undefined) return '-'
    if (distance < 1) {
        return (distance * 1000).toFixed(0) + 'm'
    }
    return distance.toFixed(1) + 'km'
}