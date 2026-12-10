// Веб-інтерфейс для REST API: таблиця записів і форма додавання/редагування.
// Яку сутність показувати, визначає атрибут data-entity у тезі <body>.

const ENTITIES = {
    championships: {
        api: '/api/championships',
        fields: [
            {name: 'name', label: 'Назва'},
            {name: 'season', label: 'Сезон', type: 'number'},
            {name: 'city', label: 'Місто'}
        ]
    },
    teams: {
        api: '/api/teams',
        fields: [
            {name: 'name', label: 'Назва'},
            {name: 'city', label: 'Місто'},
            {name: 'championship', label: 'Чемпіонат', ref: '/api/championships', show: c => c.name}
        ]
    },
    participants: {
        api: '/api/participants',
        fields: [
            {name: 'firstName', label: "Ім'я"},
            {name: 'lastName', label: 'Прізвище'},
            {name: 'role', label: 'Роль'},
            {name: 'team', label: 'Команда', ref: '/api/teams', show: t => t.name}
        ]
    }
};

const config = ENTITIES[document.body.dataset.entity];
const refOptions = {};
let isAdmin = false;
let editingId = null;

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: {'Content-Type': 'application/json'},
        ...options
    });
    if (!response.ok) {
        let text = 'Помилка ' + response.status;
        try {
            const body = await response.json();
            if (body.message) {
                text += ': ' + body.message;
            }
        } catch (e) {
            // відповідь без JSON
        }
        throw new Error(text);
    }
    return response.status === 204 ? null : response.json();
}

function showMessage(text, isError = false) {
    const box = document.getElementById('message');
    box.textContent = text;
    box.className = 'message ' + (isError ? 'error' : 'ok');
}

async function loadUser() {
    const me = await request('/api/me');
    isAdmin = me.roles.includes('ROLE_ADMIN');
    document.getElementById('username').textContent =
        me.username + (isAdmin ? ' (ADMIN)' : ' (USER)');
    document.getElementById('form-card').classList.toggle('hidden', !isAdmin);
}

async function loadRefs() {
    for (const field of config.fields.filter(f => f.ref)) {
        refOptions[field.name] = await request(field.ref);
    }
}

function buildForm() {
    const row = document.getElementById('form-fields');
    row.innerHTML = '';
    for (const field of config.fields) {
        const label = document.createElement('label');
        label.textContent = field.label;
        let input;
        if (field.ref) {
            input = document.createElement('select');
            for (const item of refOptions[field.name]) {
                const option = document.createElement('option');
                option.value = item.id;
                option.textContent = field.show(item);
                input.appendChild(option);
            }
        } else {
            input = document.createElement('input');
            input.type = field.type || 'text';
            input.required = true;
        }
        input.id = 'field-' + field.name;
        label.appendChild(input);
        row.appendChild(label);
    }
}

async function loadTable() {
    const items = await request(config.api);
    const head = document.getElementById('table-head');
    const body = document.getElementById('table-body');

    head.innerHTML = '';
    const headers = ['ID', ...config.fields.map(f => f.label)];
    if (isAdmin) {
        headers.push('Дії');
    }
    for (const title of headers) {
        const th = document.createElement('th');
        th.textContent = title;
        head.appendChild(th);
    }

    body.innerHTML = '';
    for (const item of items) {
        const tr = document.createElement('tr');
        const values = [item.id, ...config.fields.map(f =>
            f.ref ? (item[f.name] ? f.show(item[f.name]) : '') : item[f.name])];
        for (const value of values) {
            const td = document.createElement('td');
            td.textContent = value ?? '';
            tr.appendChild(td);
        }
        if (isAdmin) {
            const td = document.createElement('td');
            td.className = 'actions';
            const edit = document.createElement('button');
            edit.textContent = 'Змінити';
            edit.onclick = () => startEdit(item);
            const remove = document.createElement('button');
            remove.textContent = 'Видалити';
            remove.className = 'danger';
            remove.onclick = () => removeItem(item.id);
            td.append(edit, remove);
            tr.appendChild(td);
        }
        body.appendChild(tr);
    }
}

function startEdit(item) {
    editingId = item.id;
    for (const field of config.fields) {
        const input = document.getElementById('field-' + field.name);
        input.value = field.ref ? item[field.name].id : item[field.name];
    }
    document.getElementById('form-title').textContent = 'Редагування запису id=' + item.id;
    document.getElementById('save-button').textContent = 'Зберегти зміни';
    document.getElementById('cancel-button').classList.remove('hidden');
}

function resetForm() {
    editingId = null;
    document.getElementById('entity-form').reset();
    document.getElementById('form-title').textContent = 'Додавання нового запису';
    document.getElementById('save-button').textContent = 'Додати';
    document.getElementById('cancel-button').classList.add('hidden');
}

async function saveItem(event) {
    event.preventDefault();
    const data = {};
    for (const field of config.fields) {
        const value = document.getElementById('field-' + field.name).value;
        if (field.ref) {
            data[field.name] = {id: Number(value)};
        } else if (field.type === 'number') {
            data[field.name] = Number(value);
        } else {
            data[field.name] = value;
        }
    }
    try {
        if (editingId) {
            await request(config.api + '/' + editingId, {method: 'PUT', body: JSON.stringify(data)});
            showMessage('Запис id=' + editingId + ' оновлено');
        } else {
            const saved = await request(config.api, {method: 'POST', body: JSON.stringify(data)});
            showMessage('Додано запис id=' + saved.id);
        }
        resetForm();
        await loadTable();
    } catch (e) {
        showMessage(e.message, true);
    }
}

async function removeItem(id) {
    if (!confirm('Видалити запис id=' + id + '?')) {
        return;
    }
    try {
        await request(config.api + '/' + id, {method: 'DELETE'});
        showMessage('Запис id=' + id + ' видалено');
        if (editingId === id) {
            resetForm();
        }
        await loadTable();
    } catch (e) {
        showMessage(e.message, true);
    }
}

async function init() {
    try {
        await loadUser();
        if (isAdmin) {
            await loadRefs();
            buildForm();
            document.getElementById('entity-form').onsubmit = saveItem;
            document.getElementById('cancel-button').onclick = resetForm;
        }
        await loadTable();
    } catch (e) {
        showMessage(e.message, true);
    }
}

init();
