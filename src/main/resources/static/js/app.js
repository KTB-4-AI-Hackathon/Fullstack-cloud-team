// 서버가 그린 화면 위에서, 갱신이 필요한 부분만 API로 가져와 바꾼다.

// --- 서버 상태 카드 ---

const statusEl = document.getElementById('status');
const databaseEl = document.getElementById('database');
const checkedAtEl = document.getElementById('checked-at');
const refreshButton = document.getElementById('refresh-button');

async function loadHealth() {
    refreshButton.disabled = true;
    try {
        const response = await fetch('/api/health');
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const data = await response.json();
        statusEl.textContent = data.status;
        databaseEl.textContent = data.database;
        checkedAtEl.textContent = data.checkedAt;
    } catch (error) {
        statusEl.textContent = 'DOWN';
        databaseEl.textContent = '-';
        checkedAtEl.textContent = error.message;
    } finally {
        refreshButton.disabled = false;
    }
}

refreshButton.addEventListener('click', loadHealth);
loadHealth();
