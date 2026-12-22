const get = id => document.getElementById(id)
const tabs = document.querySelectorAll('[data-view]')
let view = 'students'
let page = 1
let totalPages = 1
let query = ''
let version = 0

async function api(path, method = 'GET', body) {
    const response = await fetch('/api/' + path, { method, body })
    const data = await response.json()
    if (!response.ok) throw new Error(data.error)
    return data
}

function showError(error) {
    get('message').className = 'error'
    get('message').textContent = error.message
}

function edit(student) {
    get('name').textContent = student.hoTen + ' · ' + student.mssv
    for (const field of ['mssv', 'toan', 'ly', 'hoa']) {
        get('grades').elements[field].value = student[field]
    }
    get('problem').textContent = ''
    get('editor').showModal()
}

function render(items) {
    const stats = view === 'statistics'
    const columns = stats ? ['Lớp', 'Sĩ số', 'Giỏi', 'Khá', 'Trung bình', 'Yếu', 'Cảnh báo']
        : ['MSSV', 'Họ tên', 'Lớp', 'Toán', 'Lý', 'Hóa', 'ĐTB', 'Xếp loại', 'Thao tác']
    if (view === 'ranking') columns.unshift('Hạng')
    get('head').replaceChildren()
    get('rows').replaceChildren()
    const header = get('head').insertRow()
    for (const title of columns) {
        const th = document.createElement('th')
        th.textContent = title
        header.append(th)
    }
    const labels = { Gioi: 'Giỏi', Kha: 'Khá', 'Trung binh': 'Trung bình', Yeu: 'Yếu', 'Canh bao hoc vu': 'Cảnh báo' }
    for (const s of items) {
        const row = get('rows').insertRow()
        const values = stats ? [s.lop, s.total, s.gioi, s.kha, s.trungBinh, s.yeu, s.canhBao]
            : [s.mssv, s.hoTen, s.lop, s.toan, s.ly, s.hoa, s.tb.toFixed(2), labels[s.xepLoai]]
        if (view === 'ranking') values.unshift(s.rank)
        for (const value of values) row.insertCell().textContent = value
        if (!stats) {
            const button = document.createElement('button')
            button.textContent = 'Sửa điểm'
            button.onclick = () => edit(s)
            row.insertCell().append(button)
        }
    }
}

function renderPageControl() {
    const container = get('page')
    container.replaceChildren()
    const before = document.createTextNode('Trang ')
    const input = document.createElement('input')
    input.type = 'number'
    input.id = 'pageInput'
    input.min = '1'
    input.max = String(totalPages)
    input.value = String(page)
    input.setAttribute('aria-label', 'Số trang')
    const after = document.createTextNode(` / ${totalPages}`)

    input.onfocus = () => input.select()

    const jump = () => {
        let target = parseInt(input.value, 10)
        if (isNaN(target)) {
            input.value = String(page)
            return
        }
        if (target < 1) target = 1
        if (target > totalPages) target = totalPages
        if (target !== page) {
            load(view, target)
        } else {
            input.value = String(page)
        }
    }

    input.onkeydown = event => {
        if (event.key === 'Enter') {
            event.preventDefault()
            jump()
        } else if (event.key === 'Escape') {
            input.value = String(page)
            input.blur()
        }
    }
    input.onblur = jump

    container.append(before, input, after)
}

async function load(target, number = 1, note = '') {
    const request = ++version
    try {
        let data
        if (target === 'search') {
            const student = await api('search?mssv=' + encodeURIComponent(query))
            data = { items: [student], total: 1, pageSize: 1 }
        } else if (target === 'statistics') {
            const items = await api('statistics')
            data = { items, total: items.length, pageSize: items.length }
        } else {
            data = await api(target + '?page=' + number)
        }
        if (request !== version) return
        const pages = Math.max(1, Math.ceil(data.total / data.pageSize))
        if (number > pages) return load(target, pages, note)
        page = number
        totalPages = pages
        view = target
        for (const tab of tabs) tab.setAttribute('aria-pressed', tab.dataset.view === view)
        render(data.items)
        get('prev').disabled = page === 1
        get('next').disabled = page === pages
        renderPageControl()
        get('message').className = ''
        get('message').textContent = note + data.total.toLocaleString('vi-VN') + (view === 'statistics' ? ' lớp' : ' sinh viên')
    } catch (error) {
        if (request !== version) return
        if (target === 'search') {
            get('head').replaceChildren()
            get('rows').replaceChildren()
            get('page').replaceChildren()
            get('prev').disabled = true
            get('next').disabled = true
            for (const tab of tabs) tab.setAttribute('aria-pressed', 'false')
        }
        showError(error)
    }
}

for (const tab of tabs) tab.onclick = () => load(tab.dataset.view)
get('prev').onclick = () => load(view, page - 1)
get('next').onclick = () => load(view, page + 1)
get('cancel').onclick = () => get('editor').close()
get('search').onsubmit = event => {
    event.preventDefault()
    query = get('id').value.trim()
    load('search')
}
get('grades').onsubmit = async event => {
    event.preventDefault()
    try {
        const body = new URLSearchParams(new FormData(get('grades')))
        const student = await api('grades', 'PUT', body)
        get('editor').close()
        await load(view, page, `Đã lưu ${student.mssv} · `)
    } catch (error) {
        get('problem').textContent = error.message
    }
}
get('undo').onclick = async () => {
    try {
        const student = await api('undo', 'POST')
        await load(view, page, `Đã hoàn tác ${student.mssv} — ĐTB ${student.tb.toFixed(2)} · `)
    } catch (error) {
        showError(error)
    }
}
load('students')