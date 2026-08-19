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

// --- 카카오 로그인 ---

const kakaoButton = document.getElementById('kakao-login-button');
const kakaoMessage = document.getElementById('kakao-login-message');

function metaContent(name) {
    const meta = document.querySelector(`meta[name="${name}"]`);
    return meta ? meta.content.trim() : '';
}

function setUpKakaoLogin() {
    const javascriptKey = metaContent('kakao-js-key');
    const redirectUri = metaContent('kakao-redirect-uri');

    // 키가 비어 있으면 버튼만 보여주고 무엇을 채워야 하는지 알린다.
    if (!javascriptKey) {
        kakaoButton.disabled = true;
        kakaoMessage.textContent =
            'application.properties의 kakao.javascript-key가 비어 있습니다. 카카오 개발자 콘솔의 JavaScript 키를 넣어주세요.';
        return;
    }

    Kakao.init(javascriptKey);
    kakaoMessage.textContent = `로그인하면 ${redirectUri} 로 이동합니다.`;

    kakaoButton.addEventListener('click', () => {
        Kakao.Auth.authorize({ redirectUri });
    });
}

setUpKakaoLogin();
