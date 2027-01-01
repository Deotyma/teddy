import axios from 'axios';
import { mount } from '@vue/test-utils';
import { createRouter, createMemoryHistory } from 'vue-router';
import flushPromises from 'flush-promises';
import FormForgotPassword from '../src/components/FormForgotPassword.vue';
import FormResetPassword from '../src/components/FormResetPassword.vue';
import i18n from '../src/i18n/i18n.js';

jest.mock('axios');

const page = { template: '<div />' };
let router;
let log;

const mountPage = async (component, path) => {
  router = createRouter({
    history: createMemoryHistory(),
    routes: ['/authenticate', '/mot-de-passe-oublie', '/nouveau-mot-de-passe'].map((p) => ({ path: p, component: page })),
  });
  await router.push(path);
  return mount(component, { global: { plugins: [router, i18n] } });
};

const submit = async (wrapper, values) => {
  for (const [id, value] of Object.entries(values)) {
    await wrapper.find(`#${id}`).setValue(value);
  }
  await wrapper.find('form').trigger('submit');
  await flushPromises();
};

beforeEach(() => {
  localStorage.clear();
  i18n.global.locale = 'fr';
  log = jest.spyOn(console, 'error').mockImplementation(() => {});
});

afterEach(() => log.mockRestore());

describe('ask for the link', () => {
  const open = () => mountPage(FormForgotPassword, '/mot-de-passe-oublie');

  test('sends the email, then says what to do without confirming that the account exists', async () => {
    axios.post.mockResolvedValueOnce({});
    const wrapper = await open();
    await submit(wrapper, { email: ' test@example.com ' });
    expect(axios.post.mock.calls[0][0]).toMatch(/\/auth\/forgot-password$/);
    expect(axios.post.mock.calls[0][1]).toEqual({ email: 'test@example.com' });
    expect(wrapper.find('[role="status"]').text()).toContain("Si un compte existe avec l'adresse test@example.com");
    expect(wrapper.find('form').exists()).toBe(false);
  });

  test('an invalid email is not sent', async () => {
    const wrapper = await open();
    await submit(wrapper, { email: 'test' });
    expect(axios.post).not.toHaveBeenCalled();
    expect(wrapper.find('#emailErrors p').text()).toBe("L'adresse e-mail n'est pas valide.");
  });

  test.each([
    [429, "Trop d'essais."],
    [503, "L'e-mail ne peut pas partir"],
    [undefined, "L'e-mail ne peut pas partir"],
  ])('explains the error %s', async (status, message) => {
    axios.post.mockRejectedValueOnce(status ? { response: { status } } : new Error('Network Error'));
    const wrapper = await open();
    await submit(wrapper, { email: 'test@example.com' });
    expect(wrapper.find('[role="alert"]').text()).toContain(message);
  });
});

describe('choose the new password', () => {
  const open = (hash = '#a.b.c') => mountPage(FormResetPassword, `/nouveau-mot-de-passe${hash}`);
  const good = { password: 'Azerty1!', repeatPassword: 'Azerty1!' };

  test('sends the token of the link and closes the old session', async () => {
    localStorage.setItem('accessToken', 'old');
    localStorage.setItem('userId', '4');
    axios.post.mockResolvedValueOnce({});
    const wrapper = await open();
    expect(wrapper.text()).toContain('($ @ ! % * ? &)');
    await submit(wrapper, good);
    expect(axios.post.mock.calls[0][0]).toMatch(/\/auth\/reset-password$/);
    expect(axios.post.mock.calls[0][1]).toEqual({ token: 'a.b.c', password: 'Azerty1!' });
    expect(wrapper.find('[role="status"]').text()).toContain('Votre mot de passe est changé.');
    expect(wrapper.find('a').attributes('href')).toBe('/authenticate');
    expect(localStorage.length).toBe(0);
    expect(router.currentRoute.value.hash).toBe('');
  });

  test.each([
    [{ password: 'azerty1!', repeatPassword: 'azerty1!' }, 'une lettre majuscule'],
    [{ password: 'Azerty1!', repeatPassword: 'Azerty2!' }, 'ne sont pas identiques'],
  ])('a wrong form is not sent', async (values, message) => {
    const wrapper = await open();
    await submit(wrapper, values);
    expect(axios.post).not.toHaveBeenCalled();
    expect(wrapper.text()).toContain(message);
  });

  test('a used or expired link leads to a new request', async () => {
    axios.post.mockRejectedValueOnce({ response: { status: 410 } });
    const wrapper = await open();
    await submit(wrapper, good);
    expect(wrapper.find('[role="alert"]').text()).toBe('Ce lien a expiré ou a déjà servi.');
    expect(wrapper.find('a').attributes('href')).toBe('/mot-de-passe-oublie');
  });

  test('the same goes for an address without a token', async () => {
    const wrapper = await open('');
    expect(wrapper.find('form').exists()).toBe(false);
    expect(wrapper.find('a').attributes('href')).toBe('/mot-de-passe-oublie');
  });

  test('a server failure keeps the form', async () => {
    axios.post.mockRejectedValueOnce(new Error('Network Error'));
    const wrapper = await open();
    await submit(wrapper, good);
    expect(wrapper.find('[role="alert"]').text()).toContain("n'a pas pu être changé");
    expect(wrapper.find('form').exists()).toBe(true);
  });
});
