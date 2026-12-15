'use strict';

const DOMSelectors = {

  steps:       () => [1, 2, 3].map(i => document.getElementById(`step${i}`)),
  stepNodes:   () => [1, 2, 3].map(i => document.getElementById(`sn${i}`)),
  stepCircles: () => [1, 2, 3].map(i => document.getElementById(`sc${i}`)),
  stepLines:   () => [1, 2].map(i => document.getElementById(`sl${i}`)),

  eyebrow:  () => document.getElementById('formEyebrow'),
  title:    () => document.getElementById('formTitle'),
  sub:      () => document.getElementById('formSub'),
  secBadge: () => document.getElementById('secBadge'),
  secText:  () => document.getElementById('secBadgeText'),

  loginForm:  () => document.getElementById('loginForm'),
  iban:       () => document.getElementById('iban'),
  password:   () => document.getElementById('password'),
  togglePwd:  () => document.getElementById('togglePwd'),
  eyeIcon:    () => document.getElementById('eyeIcon'),
  remember:   () => document.getElementById('remember'),
  btn1:       () => document.getElementById('btn1'),
  btn1Text:   () => document.getElementById('btn1Text'),
  btn1Arr:    () => document.getElementById('btn1Arr'),
  spin1:      () => document.getElementById('spin1'),
  fb1:        () => document.getElementById('fb1'),
  attemptDots: () => [1, 2, 3].map(i => document.getElementById(`d${i}`)),

  otpBoxes:  () => [1, 2, 3, 4, 5, 6].map(i => document.getElementById(`o${i}`)),
  countdown: () => document.getElementById('countdown'),
  resendBtn: () => document.getElementById('resendBtn'),
  btn2:      () => document.getElementById('btn2'),
  btn2Text:  () => document.getElementById('btn2Text'),
  spin2:     () => document.getElementById('spin2'),
  fb2:       () => document.getElementById('fb2'),
  btnBack:   () => document.getElementById('btnBack'),
  langToggle: () => document.getElementById('langToggle'),
};

const TRANSLATIONS = {
  en: {
    brand_tagline: 'Online services',
    hero_label: 'Customer area',
    hero_title: 'Secure access to your accounts',
    hero_desc: 'View your accounts and make transactions securely.',
    ticker_label: 'Markets',
    step_label_1: 'Credentials',
    step_label_2: '2FA verification',
    step_label_3: 'Access',
    form_title: 'Credentials',
    form_sub: '',
    iban_label: 'Customer number / IBAN',
    password_label: 'Password',
    toggle_pwd_aria: 'Show password',
    attempts_label: 'Attempts remaining',
    remember_label: 'Keep me signed in',
    forgot_link: 'Forgot password?',
    btn_signin: 'Sign in',
    device_name: 'Code sent by SMS',
    device_meta: '+32 ••• ••• •78 - expires in {time}',
    device_status: 'Active',
    otp_label: '6-digit code',
    otp_hint: "Didn't receive a code?",
    btn_resend: 'Resend',
    btn_verify: 'Verify',
    btn_back: '← Back',
    success_title: 'Identity verified',
    success_sub: 'Two-factor authentication successful.\nRedirecting to your dashboard…',
    redirect_label: 'Loading dashboard',
    footer_legal: 'Legal',
    feedback: {
      fillFields: 'Please fill in all fields.',
      accountLocked: 'Account locked. Contact support: +32 2 000 0000.',
      invalidCredentials: 'Invalid credentials. {remaining} attempt(s) remaining.',
      enterOtp: 'Enter the 6-digit code.',
      incorrectCode: 'Incorrect code. Check your SMS.',
      newCodeSent: 'New code sent.'
    }
  },
  fr: {
    brand_tagline: 'Services en ligne',
    hero_label: 'Espace client',
    hero_title: 'Accès sécurisé à vos comptes',
    hero_desc: 'Consultez vos comptes et effectuez des opérations en toute sécurité.',
    ticker_label: 'Marchés',
    step_label_1: 'Identifiants',
    step_label_2: 'Vérification 2FA',
    step_label_3: 'Accès',
    form_title: 'Identifiants',
    form_sub: '',
    iban_label: 'Numéro client / IBAN',
    password_label: 'Mot de passe',
    toggle_pwd_aria: 'Afficher le mot de passe',
    attempts_label: 'Tentatives restantes',
    remember_label: 'Rester connecté',
    forgot_link: 'Mot de passe oublié ?',
    btn_signin: 'Se connecter',
    device_name: 'Code envoyé par SMS',
    device_meta: '+32 ••• ••• •78 - expire dans {time}',
    device_status: 'Actif',
    otp_label: 'Code à 6 chiffres',
    otp_hint: 'Code non reçu ?',
    btn_resend: 'Renvoyer',
    btn_verify: 'Vérifier',
    btn_back: '← Retour',
    success_title: 'Identité vérifiée',
    success_sub: "Authentification à deux facteurs réussie.\nRedirection vers votre tableau de bord…",
    redirect_label: 'Chargement du dashboard',
    footer_legal: 'Mentions légales',
    feedback: {
      fillFields: 'Veuillez remplir tous les champs.',
      accountLocked: 'Compte bloqué. Contactez le support : +32 2 000 0000.',
      invalidCredentials: 'Identifiants invalides. Il reste {remaining} tentative(s).',
      enterOtp: 'Entrez les 6 chiffres du code.',
      incorrectCode: 'Code incorrect. Vérifiez votre SMS.',
      newCodeSent: 'Nouveau code envoyé.'
    }
  }
};

let LANG = localStorage.getItem('lang') || 'en';

function t(path) {
  const parts = path.split('.');
  let cur = TRANSLATIONS[LANG];
  for (const p of parts) {
    if (!cur) return path;
    cur = cur[p];
  }
  return cur ?? path;
}

function applyTranslations() {

  const map = [
    ['.brand-tagline', 'brand_tagline'],
    ['.hero-label', 'hero_label'],
    ['.hero-title', 'hero_title'],
    ['.hero-desc', 'hero_desc'],
    ['.ticker__label', 'ticker_label'],
    ['#formTitle', 'form_title'],
    ['#formSub', 'form_sub'],
    ['label[for="iban"]', 'iban_label'],
    ['label[for="password"]', 'password_label'],
    ['.attempts-bar__label', 'attempts_label'],
    ['.checkbox-label__text', 'remember_label'],
    ['.link-muted', 'forgot_link'],
    ['#btn1Text', 'btn_signin'],
    ['#btn2Text', 'btn_verify'],
    ['#btnBack', 'btn_back'],
    ['.device-card__name', 'device_name'],
    ['.device-card__status', 'device_status'],
    ['label.field__label[for="o1"]', 'otp_label'],
    ['.otp-hint', 'otp_hint'],
    ['#resendBtn', 'btn_resend'],
    ['.success-panel__title', 'success_title'],
    ['.success-panel__sub', 'success_sub'],
    ['.redirect-label', 'redirect_label'],
    ['.panel-right__footer a.link-muted', 'footer_legal']
  ];

  map.forEach(([sel, key]) => {
    const el = document.querySelector(sel);
    if (!el) return;
    el.textContent = t(key);
  });

  const stepLabels = document.querySelectorAll('.step-node__label');
  if (stepLabels[0]) stepLabels[0].textContent = t('step_label_1');
  if (stepLabels[1]) stepLabels[1].textContent = t('step_label_2');
  if (stepLabels[2]) stepLabels[2].textContent = t('step_label_3');

  const toggle = DOMSelectors.togglePwd();
  if (toggle) toggle.setAttribute('aria-label', t('toggle_pwd_aria'));

  const devMeta = document.querySelector('.device-card__meta');
  if (devMeta) {
    const timeEl = devMeta.querySelector('#countdown');
    const timeText = timeEl ? timeEl.textContent : '05:00';
    devMeta.innerHTML = t('device_meta').replace('{time}', `<time id="countdown">${timeText}</time>`);
  }

  const lt = DOMSelectors.langToggle();
  if (lt) {
    lt.innerHTML = LANG === 'en' ? '🇬🇧 EN' : '🇫🇷 FR';
    lt.setAttribute('aria-label', LANG === 'en' ? 'Switch language to French' : 'Passer en anglais');
  }

  STEP_CONFIG[1].eyebrow = '';
  STEP_CONFIG[1].title = t('form_title');
  STEP_CONFIG[1].sub = t('form_sub');
  STEP_CONFIG[1].badge.text = LANG === 'en' ? 'Security active' : 'Sécurité active';

  STEP_CONFIG[2].eyebrow = LANG === 'en' ? 'Step 2 of 3' : 'Étape 2 sur 3';
  STEP_CONFIG[2].title = t('step_label_2');
  STEP_CONFIG[2].sub = LANG === 'en' ? 'Enter the code sent via SMS.' : 'Saisissez le code reçu par SMS.';
  STEP_CONFIG[2].badge.text = LANG === 'en' ? 'Two-factor authentication' : 'Authentification à deux facteurs';

  STEP_CONFIG[3].eyebrow = LANG === 'en' ? 'Done' : 'Terminé';
  STEP_CONFIG[3].title = LANG === 'en' ? 'Access granted' : 'Accès accordé';
  STEP_CONFIG[3].sub = LANG === 'en' ? 'Redirecting…' : 'Redirection en cours…';
  STEP_CONFIG[3].badge.text = LANG === 'en' ? 'Encrypted session' : 'Session chiffrée';
}

function setLanguage(lang) {
  const lt = DOMSelectors.langToggle();
  const panel = document.querySelector('.panel-right');
  if (lt) {
    lt.classList.add('fade-out');
    if (panel) panel.classList.add('lang-fade');
    setTimeout(() => {
      LANG = lang;
      localStorage.setItem('lang', lang);
      applyTranslations();

      requestAnimationFrame(() => {
        lt.classList.remove('fade-out');
        if (panel) panel.classList.remove('lang-fade');
      });
    }, 320);
  } else {
    LANG = lang;
    localStorage.setItem('lang', lang);
    applyTranslations();
  }
}

const ICON_EYE_OPEN = `<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>`;
const ICON_EYE_SHUT = `<path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/>
  <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/>
  <line x1="1" y1="1" x2="23" y2="23"/>`;
const ICON_CHECK = `<svg width="11" height="11" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
  <path d="M20 6L9 17l-5-5"/></svg>`;

const FormValidator = {
  isIbanValid(value) {

    return value.replace(/\s/g, '').length >= 8;
  },

  isPasswordValid(value) {
    return value.length >= 6;
  },

  isOtpComplete(boxes) {
    return boxes.every(box => box.value.trim() !== '');
  },

  getOtpCode(boxes) {
    return boxes.map(box => box.value).join('');
  },
};

const UIManager = {
  setFeedback(element, type, message) {
    element.className = `feedback feedback--${type}`;
    element.textContent = message;
  },

  clearFeedback(element) {
    element.className = 'feedback';
    element.textContent = '';
  },

  setButtonLoading(btn, spinner, textEl, arrowEl, isLoading) {
    btn.disabled = isLoading;
    spinner.style.display    = isLoading ? 'block' : 'none';
    textEl.style.display     = isLoading ? 'none'  : 'inline';
    if (arrowEl) arrowEl.style.display = isLoading ? 'none' : 'block';
  },

  markAttemptUsed(dots, index) {
    if (dots[index]) dots[index].classList.add('attempt-dot--used');
  },

  disableButton(btn) {
    btn.disabled = true;
  },

  updateSecurityBadge(text, isGold = false) {
    const badge = DOMSelectors.secBadge();
    const label = DOMSelectors.secText();
    if (!badge || !label) return;

    label.textContent = text;
    badge.style.borderColor = isGold ? 'rgba(200,168,75,.4)' : 'rgba(82,160,122,.3)';
    badge.style.color       = isGold ? 'var(--color-gold)'   : 'var(--color-success)';
  },

  updateHeader(eyebrow, title, sub) {
    DOMSelectors.eyebrow().textContent = eyebrow;
    DOMSelectors.title().textContent   = title;
    DOMSelectors.sub().textContent     = sub;
  },

  togglePasswordVisibility(input, iconEl) {
    const isHidden = input.type === 'password';
    input.type = isHidden ? 'text' : 'password';
    iconEl.innerHTML = isHidden ? ICON_EYE_SHUT : ICON_EYE_OPEN;
  },
};

const OTPHandler = {
  init() {
    const boxes = DOMSelectors.otpBoxes();

    boxes.forEach((box, index) => {
      box.addEventListener('input',   e => this._onInput(e, boxes, index));
      box.addEventListener('keydown', e => this._onKeydown(e, boxes, index));
      box.addEventListener('paste',   e => this._onPaste(e, boxes));
    });
  },

  _onInput(event, boxes, index) {
    const raw = event.target.value.replace(/\D/g, '');
    event.target.value = raw.slice(-1);
    event.target.classList.toggle('otp-box--filled', !!event.target.value);

    if (raw && index < boxes.length - 1) {
      boxes[index + 1].focus();
    }
  },

  _onKeydown(event, boxes, index) {
    if (event.key === 'Backspace' && !boxes[index].value && index > 0) {
      boxes[index - 1].focus();
      boxes[index - 1].value = '';
      boxes[index - 1].classList.remove('otp-box--filled');
    }
  },

  _onPaste(event, boxes) {
    event.preventDefault();
    const digits = event.clipboardData.getData('text').replace(/\D/g, '').slice(0, 6);
    digits.split('').forEach((char, i) => {
      if (boxes[i]) {
        boxes[i].value = char;
        boxes[i].classList.add('otp-box--filled');
      }
    });
    const nextEmpty = boxes[digits.length];
    if (nextEmpty) nextEmpty.focus();
  },

  reset() {
    DOMSelectors.otpBoxes().forEach(box => {
      box.value = '';
      box.classList.remove('otp-box--filled');
    });
    DOMSelectors.otpBoxes()[0].focus();
  },
};

const Timer = {
  _intervalId: null,
  _seconds: 300,

  start() {
    this.stop();
    this._seconds = 300;
    this._tick();
    this._intervalId = setInterval(() => this._tick(), 1000);
  },

  stop() {
    if (this._intervalId) {
      clearInterval(this._intervalId);
      this._intervalId = null;
    }
  },

  _tick() {
    const el = DOMSelectors.countdown();
    if (!el) return;

    if (this._seconds <= 0) {
      el.textContent = 'expiré';
      this.stop();
      return;
    }

    const m = String(Math.floor(this._seconds / 60)).padStart(2, '0');
    const s = String(this._seconds % 60).padStart(2, '0');
    el.textContent = `${m}:${s}`;
    this._seconds--;
  },
};

const AuthService = {
  _challengeId: null,

  async login(iban, password) {
    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ iban, password })
      });
      const data = await response.json();
      if (!response.ok) {
        return { success: false, message: data.message };
      }
      this._challengeId = data.challengeId;
      return { success: true, demoOtpHint: data.demoOtpHint };
    } catch {
      return { success: false, message: 'Server unreachable.' };
    }
  },

  async verifyOtp(code) {
    try {
      const response = await fetch('/api/auth/verify-otp', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ challengeId: this._challengeId, code })
      });
      const data = await response.json();
      if (!response.ok) {
        return { success: false, message: data.message };
      }
      sessionStorage.setItem('statebank_client_id', String(data.clientId));
      sessionStorage.setItem('statebank_client_name', data.clientName || '');
      return { success: true };
    } catch {
      return { success: false, message: 'Server unreachable.' };
    }
  },
};

const STEP_CONFIG = {
  1: {
    eyebrow: '',
    title:   'Credentials',
    sub:     '',
    badge:   { text: 'Sécurité active', gold: false },
  },
  2: {
    eyebrow: 'Step 2 of 3',
    title:   'Verification',
    sub:     'Enter the code sent via SMS.',
    badge:   { text: 'Two-factor authentication', gold: false },
  },
  3: {
    eyebrow: 'Done',
    title:   'Access granted',
    sub:     'Redirecting…',
    badge:   { text: 'Encrypted session', gold: true },
  },
};

const StepManager = {
  _current: 1,

  goTo(n) {
    const steps   = DOMSelectors.steps();
    const nodes   = DOMSelectors.stepNodes();
    const circles = DOMSelectors.stepCircles();
    const lines   = DOMSelectors.stepLines();
    const config  = STEP_CONFIG[n];

    steps.forEach((panel, i) => {
      panel.classList.toggle('step-panel--active', i + 1 === n);
    });

    nodes.forEach((node, i) => {
      const step = i + 1;
      node.className = 'step-node' +
        (step < n  ? ' step-node--done'   : '') +
        (step === n ? ' step-node--active' : '');

      circles[i].innerHTML = step < n ? ICON_CHECK : String(step);
    });

    lines.forEach((line, i) => {
      line.classList.toggle('step-bar__line--filled', i + 1 < n);
    });

    UIManager.updateHeader(config.eyebrow, config.title, config.sub);
    UIManager.updateSecurityBadge(config.badge.text, config.badge.gold);

    const divider = document.querySelector('.panel-right__divider');
    const sessInfo = document.querySelector('.session-info');
    if (divider)  divider.style.display  = n === 3 ? 'none' : '';
    if (sessInfo) sessInfo.style.display = n === 3 ? 'none' : '';

    if (n === 2) Timer.start();
    if (n === 3) this._onSuccess();

    this._current = n;
  },

  _onSuccess() {
    setTimeout(() => {

      window.location.href = '/dashboard.html';
    }, 1200);
  },
};

const App = {
  _attempts: 0,
  MAX_ATTEMPTS: 3,

  init() {
    this._bindStep1();
    this._bindStep2();
    this._bindIbanFormat();
    this._bindTogglePassword();

    const lt = DOMSelectors.langToggle();
    if (lt) {
      lt.addEventListener('click', () => setLanguage(LANG === 'en' ? 'fr' : 'en'));
    }

    applyTranslations();
  },

  _bindStep1() {
    DOMSelectors.loginForm().addEventListener('submit', async e => {
      e.preventDefault();
      const iban     = DOMSelectors.iban().value.trim();
      const password = DOMSelectors.password().value;
      const fb       = DOMSelectors.fb1();

      UIManager.clearFeedback(fb);

      if (!iban || !password) {
        UIManager.setFeedback(fb, 'error', t('feedback.fillFields'));
        return;
      }

      UIManager.setButtonLoading(
        DOMSelectors.btn1(), DOMSelectors.spin1(),
        DOMSelectors.btn1Text(), DOMSelectors.btn1Arr(), true
      );

      const result = await AuthService.login(iban, password);

      UIManager.setButtonLoading(
        DOMSelectors.btn1(), DOMSelectors.spin1(),
        DOMSelectors.btn1Text(), DOMSelectors.btn1Arr(), false
      );

      if (result.success) {
        StepManager.goTo(2);
        if (result.demoOtpHint) {
          UIManager.setFeedback(DOMSelectors.fb2(), 'success', `Demo OTP: ${result.demoOtpHint}`);
        }
      } else {
        this._handleFailedAttempt(fb);
      }
    });
  },

  _handleFailedAttempt(fb) {
    this._attempts++;
    UIManager.markAttemptUsed(DOMSelectors.attemptDots(), this._attempts - 1);

    if (this._attempts >= this.MAX_ATTEMPTS) {
      UIManager.setFeedback(fb, 'error', t('feedback.accountLocked'));
      UIManager.disableButton(DOMSelectors.btn1());
    } else {
      const remaining = this.MAX_ATTEMPTS - this._attempts;
      UIManager.setFeedback(fb, 'error', t('feedback.invalidCredentials').replace('{remaining}', remaining));
      DOMSelectors.password().value = '';
    }
  },

  _bindStep2() {
    OTPHandler.init();

    DOMSelectors.btn2().addEventListener('click', async () => {
      const boxes = DOMSelectors.otpBoxes();
      const fb    = DOMSelectors.fb2();

      if (!FormValidator.isOtpComplete(boxes)) {
        UIManager.setFeedback(fb, 'error', t('feedback.enterOtp'));
        return;
      }

      UIManager.setButtonLoading(
        DOMSelectors.btn2(), DOMSelectors.spin2(),
        DOMSelectors.btn2Text(), null, true
      );

      const { success } = await AuthService.verifyOtp(FormValidator.getOtpCode(boxes));

      UIManager.setButtonLoading(
        DOMSelectors.btn2(), DOMSelectors.spin2(),
        DOMSelectors.btn2Text(), null, false
      );

      if (success) {
        Timer.stop();
        StepManager.goTo(3);
      } else {
        UIManager.setFeedback(fb, 'error', t('feedback.incorrectCode'));
        OTPHandler.reset();
      }
    });

    DOMSelectors.btnBack().addEventListener('click', () => {
      Timer.stop();
      StepManager.goTo(1);
    });

    DOMSelectors.resendBtn().addEventListener('click', () => {
      OTPHandler.reset();
      UIManager.setFeedback(DOMSelectors.fb2(), 'success', t('feedback.newCodeSent'));
      Timer.start();
    });
  },

  _bindIbanFormat() {
    DOMSelectors.iban().addEventListener('input', e => {
      const raw = e.target.value.replace(/\s/g, '').toUpperCase();
      e.target.value = raw.match(/.{1,4}/g)?.join(' ') ?? raw;
    });
  },

  _bindTogglePassword() {
    DOMSelectors.togglePwd().addEventListener('click', () => {
      UIManager.togglePasswordVisibility(
        DOMSelectors.password(),
        DOMSelectors.eyeIcon()
      );
    });
  },
};

document.addEventListener('DOMContentLoaded', () => App.init());
