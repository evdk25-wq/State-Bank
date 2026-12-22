'use strict';

const TRANSLATIONS = {
  fr: {
    step1_title: 'Connexion',
    step2_title: 'Vérification 2FA',
    step3_title: 'Connexion réussie',
    iban_label: 'Numéro client ou IBAN',
    password_label: 'Mot de passe',
    show_pwd: 'Afficher',
    hide_pwd: 'Masquer',
    btn_continue: 'Continuer',
    btn_loading: 'Chargement...',
    btn_verify: 'Vérifier',
    btn_back: 'Retour',
    btn_resend: 'Renvoyer',
    otp_label: 'Code 2FA',
    verified_sub: 'Redirection...',
    err_fill: 'Veuillez remplir tous les champs.',
    err_locked: 'Trop de tentatives échouées.',
    err_creds: 'Identifiants invalides.',
    err_otp_incomplete: 'Saisissez les 6 chiffres.',
    err_otp_invalid: 'Code incorrect.',
    msg_otp_resent: 'Code renvoyé.',
    expired: 'Expiré',
  },
  en: {
    step1_title: 'Sign in',
    step2_title: '2FA Verification',
    step3_title: 'Signed in',
    iban_label: 'Customer ID or IBAN',
    password_label: 'Password',
    show_pwd: 'Show',
    hide_pwd: 'Hide',
    btn_continue: 'Continue',
    btn_loading: 'Loading...',
    btn_verify: 'Verify',
    btn_back: 'Back',
    btn_resend: 'Resend',
    otp_label: '2FA code',
    verified_sub: 'Redirecting...',
    err_fill: 'Please fill in all fields.',
    err_locked: 'Too many failed attempts.',
    err_creds: 'Invalid credentials.',
    err_otp_incomplete: 'Enter all 6 digits.',
    err_otp_invalid: 'Incorrect code.',
    msg_otp_resent: 'Code resent.',
    expired: 'Expired',
  },
};

let lang = localStorage.getItem('lang') === 'en' ? 'en' : 'fr';
let currentStep = 1;
let challengeId = null;
let attempts = 0;
let timerId = null;
let secondsLeft = 300;
const MAX_ATTEMPTS = 3;

const el = {
  langToggle: document.getElementById('langToggle'),
  formTitle: document.getElementById('formTitle'),
  steps: [1, 2, 3].map(i => document.getElementById(`step${i}`)),
  loginForm: document.getElementById('loginForm'),
  iban: document.getElementById('iban'),
  password: document.getElementById('password'),
  togglePwd: document.getElementById('togglePwd'),
  btn1: document.getElementById('btn1'),
  btn1Text: document.getElementById('btn1Text'),
  fb1: document.getElementById('fb1'),
  otpBoxes: [1, 2, 3, 4, 5, 6].map(i => document.getElementById(`o${i}`)),
  countdown: document.getElementById('countdown'),
  btn2: document.getElementById('btn2'),
  btn2Text: document.getElementById('btn2Text'),
  btnBack: document.getElementById('btnBack'),
  resendBtn: document.getElementById('resendBtn'),
  fb2: document.getElementById('fb2'),
};

function t(key) {
  return TRANSLATIONS[lang][key] ?? key;
}

function setFeedback(node, type, msg) {
  node.className = type ? `feedback feedback--${type}` : 'feedback';
  node.textContent = msg;
}

function applyTranslations() {
  document.documentElement.lang = lang;
  el.langToggle.textContent = lang.toUpperCase();
  document.querySelectorAll('[data-i18n]').forEach(node => {
    node.textContent = t(node.getAttribute('data-i18n'));
  });
  el.togglePwd.textContent = el.password.type === 'password' ? t('show_pwd') : t('hide_pwd');
  el.formTitle.textContent = t(`step${currentStep}_title`);
}

function goToStep(step) {
  currentStep = step;
  el.steps.forEach((panel, idx) => panel.classList.toggle('step-panel--active', idx + 1 === step));
  el.formTitle.textContent = t(`step${step}_title`);

  if (step === 2) {
    startTimer();
    el.otpBoxes[0].focus();
  } else {
    stopTimer();
  }

  if (step === 3) {
    setTimeout(() => {
      window.location.href = '/dashboard.html';
    }, 500);
  }
}

function startTimer() {
  stopTimer();
  secondsLeft = 300;
  tickTimer();
  timerId = setInterval(tickTimer, 1000);
}

function stopTimer() {
  if (timerId) {
    clearInterval(timerId);
    timerId = null;
  }
}

function tickTimer() {
  if (secondsLeft <= 0) {
    el.countdown.textContent = t('expired');
    stopTimer();
    return;
  }
  const m = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
  const s = String(secondsLeft % 60).padStart(2, '0');
  el.countdown.textContent = `${m}:${s}`;
  secondsLeft--;
}

function resetOtp() {
  el.otpBoxes.forEach(box => {
    box.value = '';
  });
  el.otpBoxes[0].focus();
}

function initOtpInputs() {
  el.otpBoxes.forEach((box, idx) => {
    box.addEventListener('input', e => {
      const digit = e.target.value.replace(/\D/g, '').slice(-1);
      e.target.value = digit;
      if (digit && idx < el.otpBoxes.length - 1) el.otpBoxes[idx + 1].focus();
    });

    box.addEventListener('keydown', e => {
      if (e.key === 'Backspace' && !box.value && idx > 0) {
        el.otpBoxes[idx - 1].focus();
        el.otpBoxes[idx - 1].value = '';
      }
    });

    box.addEventListener('paste', e => {
      e.preventDefault();
      const digits = e.clipboardData.getData('text').replace(/\D/g, '').slice(0, 6);
      digits.split('').forEach((d, i) => {
        if (el.otpBoxes[i]) el.otpBoxes[i].value = d;
      });
      const next = el.otpBoxes[Math.min(digits.length, 5)];
      if (next) next.focus();
    });
  });
}

el.langToggle.addEventListener('click', () => {
  lang = lang === 'fr' ? 'en' : 'fr';
  localStorage.setItem('lang', lang);
  applyTranslations();
});

el.togglePwd.addEventListener('click', () => {
  const hidden = el.password.type === 'password';
  el.password.type = hidden ? 'text' : 'password';
  el.togglePwd.textContent = hidden ? t('hide_pwd') : t('show_pwd');
});

el.iban.addEventListener('input', e => {
  const raw = e.target.value.replace(/\s/g, '').toUpperCase();
  e.target.value = raw.match(/.{1,4}/g)?.join(' ') ?? raw;
});

el.loginForm.addEventListener('submit', async e => {
  e.preventDefault();
  setFeedback(el.fb1, '', '');

  const iban = el.iban.value.trim();
  const password = el.password.value;
  if (!iban || !password) {
    setFeedback(el.fb1, 'error', t('err_fill'));
    return;
  }

  el.btn1.disabled = true;
  el.btn1Text.textContent = t('btn_loading');

  try {
    const res = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ iban, password }),
    });
    const data = await res.json();

    if (res.ok) {
      challengeId = data.challengeId;
      goToStep(2);
    } else {
      attempts++;
      if (attempts >= MAX_ATTEMPTS) {
        setFeedback(el.fb1, 'error', t('err_locked'));
        return;
      }
      setFeedback(el.fb1, 'error', data.message || t('err_creds'));
      el.password.value = '';
    }
  } catch {
    setFeedback(el.fb1, 'error', 'Serveur inaccessible.');
  } finally {
    if (attempts < MAX_ATTEMPTS) el.btn1.disabled = false;
    el.btn1Text.textContent = t('btn_continue');
  }
});

el.btn2.addEventListener('click', async () => {
  const code = el.otpBoxes.map(b => b.value).join('');
  if (code.length < 6) {
    setFeedback(el.fb2, 'error', t('err_otp_incomplete'));
    return;
  }

  el.btn2.disabled = true;
  el.btn2Text.textContent = t('btn_loading');

  try {
    const res = await fetch('/api/auth/verify-otp', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ challengeId, code }),
    });
    const data = await res.json();

    if (res.ok) {
      sessionStorage.setItem('statebank_client_id', String(data.clientId));
      sessionStorage.setItem('statebank_client_name', data.clientName || '');
      goToStep(3);
    } else {
      setFeedback(el.fb2, 'error', data.message || t('err_otp_invalid'));
      resetOtp();
    }
  } catch {
    setFeedback(el.fb2, 'error', 'Serveur inaccessible.');
  } finally {
    el.btn2.disabled = false;
    el.btn2Text.textContent = t('btn_verify');
  }
});

el.btnBack.addEventListener('click', () => {
  setFeedback(el.fb2, '', '');
  goToStep(1);
});

el.resendBtn.addEventListener('click', () => {
  resetOtp();
  setFeedback(el.fb2, 'success', t('msg_otp_resent'));
  startTimer();
});

document.addEventListener('DOMContentLoaded', () => {
  initOtpInputs();
  applyTranslations();
});
