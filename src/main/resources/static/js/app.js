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

// --- 카카오 API 테스트 ---
// 로그인한 상태에서만 화면에 존재한다.

const apiButtons = document.querySelectorAll('.api-button');
const apiResultBox = document.getElementById('api-result-box');
const apiEndpointEl = document.getElementById('api-endpoint');
const apiStatusEl = document.getElementById('api-status');
const apiResultEl = document.getElementById('api-result');
const apiGuideEl = document.getElementById('api-guide');

/**
 * 카카오 에러 코드별로 무엇을 해야 하는지 알려준다.
 * 코드만 보고 원인을 짐작하기 어려워서 화면에 같이 띄운다.
 */
function guideFor(status, body) {
    if (status === 200) {
        return '';
    }
    if (body.includes('insufficient scopes') || body.includes('-402')) {
        return '동의항목이 부족합니다. 카카오 콘솔 > 제품 설정 > 카카오 로그인 > 동의항목에서 필요한 항목을 켜고, 기존 동의를 끊은 뒤 다시 로그인하세요.';
    }
    if (status === 401) {
        return '액세스 토큰이 만료되었거나 유효하지 않습니다. 로그아웃 후 다시 로그인하세요.';
    }
    if (status === 403) {
        return '권한이 없습니다. 카카오 콘솔에서 해당 API 사용 설정과 동의항목을 확인하세요.';
    }
    return '';
}

function prettify(raw) {
    try {
        return JSON.stringify(JSON.parse(raw), null, 2);
    } catch {
        return raw;
    }
}

async function callKakaoApi(button) {
    apiButtons.forEach(b => { b.disabled = true; });
    apiResultBox.hidden = false;
    apiEndpointEl.textContent = '호출 중...';
    apiStatusEl.textContent = '';
    apiResultEl.textContent = '';
    apiGuideEl.hidden = true;

    try {
        const response = await fetch(button.dataset.api);
        const data = await response.json();

        if (data.error) {
            apiEndpointEl.textContent = button.dataset.api;
            apiStatusEl.textContent = response.status;
            apiStatusEl.className = 'api-status-fail';
            apiResultEl.textContent = data.error;
            return;
        }

        const body = data.body || '';
        apiEndpointEl.textContent = data.endpoint;
        apiStatusEl.textContent = data.status;
        apiStatusEl.className = data.status === 200 ? 'api-status-ok' : 'api-status-fail';
        apiResultEl.textContent = prettify(body);

        const guide = guideFor(data.status, body);
        apiGuideEl.textContent = guide;
        apiGuideEl.hidden = !guide;
    } catch (error) {
        apiEndpointEl.textContent = button.dataset.api;
        apiStatusEl.textContent = '실패';
        apiStatusEl.className = 'api-status-fail';
        apiResultEl.textContent = error.message;
    } finally {
        apiButtons.forEach(b => { b.disabled = false; });
    }
}

apiButtons.forEach(button => {
    button.addEventListener('click', () => callKakaoApi(button));
});
