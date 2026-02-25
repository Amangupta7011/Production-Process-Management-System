const API_URL = '/api/production';

// DOM Elements
const viewDashboard = document.getElementById('view-dashboard');
const viewNewPart = document.getElementById('view-new-part');
const partsTbody = document.getElementById('parts-tbody');
const modal = document.getElementById('action-modal');

// Application State
let currentParts = [];
let activePartId = null;

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    loadParts();
    setupNavigation();
    setupForms();
});

function setupNavigation() {
    document.getElementById('nav-dashboard').addEventListener('click', (e) => {
        document.querySelectorAll('.nav-item').forEach(btn => btn.classList.remove('active'));
        e.currentTarget.classList.add('active');
        document.getElementById('page-title').textContent = "Factory Dashboard";
        viewDashboard.classList.remove('hidden');
        viewNewPart.classList.add('hidden');
        loadParts();
    });

    document.getElementById('nav-new-part').addEventListener('click', (e) => {
        document.querySelectorAll('.nav-item').forEach(btn => btn.classList.remove('active'));
        e.currentTarget.classList.add('active');
        document.getElementById('page-title').textContent = "Component Blueprinting";
        viewDashboard.classList.add('hidden');
        viewNewPart.classList.remove('hidden');
    });
}

function setupForms() {
    document.getElementById('form-add-part').addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('part-name').value;
        const description = document.getElementById('part-desc').value;

        try {
            const res = await fetch(`${API_URL}/parts`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name, description })
            });
            if (res.ok) {
                document.getElementById('form-add-part').reset();
                document.getElementById('nav-dashboard').click(); // jump back to dash
            }
        } catch (error) {
            console.error("Error creating part:", error);
        }
    });
}

async function loadParts() {
    try {
        const res = await fetch(`${API_URL}/parts`);
        currentParts = await res.json();
        updateDashboard(currentParts);
        renderTable(currentParts);
    } catch (error) {
        console.error("Error loading parts:", error);
    }
}

function updateDashboard(parts) {
    document.getElementById('stat-total-parts').textContent = parts.length;
    document.getElementById('stat-in-production').textContent = parts.filter(p => !['DESIGN', 'DELIVERED', 'FAILED_QUALITY_CHECK'].includes(p.status)).length;
    document.getElementById('stat-failed').textContent = parts.filter(p => p.status === 'FAILED_QUALITY_CHECK').length;
}

function getStatusBadge(status) {
    if (status === 'DESIGN') return '<span class="status-badge badge-design">Design</span>';
    if (status === 'FAILED_QUALITY_CHECK') return '<span class="status-badge badge-fail">Failed QA</span>';
    if (status === 'APPROVED_FOR_DELIVERY') return '<span class="status-badge badge-pass">Approved</span>';
    return `<span class="status-badge badge-prod">${status.replace('_', ' ')}</span>`;
}

function renderTable(parts) {
    partsTbody.innerHTML = '';

    parts.forEach(part => {
        const tr = document.createElement('tr');

        const latestStage = (part.stages && part.stages.length > 0) ? part.stages[part.stages.length - 1].stageName : "Awaiting Routing";

        tr.innerHTML = `
            <td style="color: var(--text-muted); font-family: monospace;">#${part.id.toString().padStart(4, '0')}</td>
            <td style="font-weight: 500;">
                ${part.name}
                <div style="font-size: 0.8rem; color: var(--text-muted); font-weight: 400;">Stage: ${latestStage}</div>
            </td>
            <td>${getStatusBadge(part.status)}</td>
            <td style="display: flex; gap: 8px;">
                <button class="btn-secondary" style="padding: 6px 12px; font-size: 0.8rem;" onclick="openModal(${part.id}, 'STAGE')">Move Stage</button>
                <button class="btn-secondary" style="padding: 6px 12px; font-size: 0.8rem;" onclick="openModal(${part.id}, 'AUDIT')">Log Audit</button>
            </td>
        `;
        partsTbody.appendChild(tr);
    });
}

// Modal Logic
function openModal(partId, type) {
    activePartId = partId;
    modal.classList.remove('hidden');

    document.getElementById('modal-title').textContent = type === 'STAGE' ? "Transition Stage" : "Quality Audit";
    document.getElementById('modal-desc').textContent = `Target Part Configuration: #${partId.toString().padStart(4, '0')}`;

    document.getElementById('modal-stage-form').classList.toggle('hidden', type !== 'STAGE');
    document.getElementById('modal-audit-form').classList.toggle('hidden', type !== 'AUDIT');
}

function closeModal() {
    modal.classList.add('hidden');
    activePartId = null;
}

async function submitStage() {
    const stageName = document.getElementById('stage-select').value;
    try {
        await fetch(`${API_URL}/parts/${activePartId}/stages`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ stageName })
        });
        closeModal();
        loadParts();
    } catch (e) { console.error(e); }
}

async function submitAudit() {
    const result = document.getElementById('audit-result').value;
    const remarks = document.getElementById('audit-remarks').value;

    try {
        await fetch(`${API_URL}/parts/${activePartId}/audits`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ result, remarks, inspectorName: "Automated Tech" })
        });
        document.getElementById('audit-remarks').value = '';
        closeModal();
        loadParts();
    } catch (e) { console.error(e); }
}
