import axios from 'axios';
import { mount } from '@vue/test-utils';
import FormSignUp from '../src/components/FormSignUp.vue';
import { createRouter, createWebHistory } from 'vue-router';
import flushPromises from 'flush-promises';
import i18n from '../src/i18n/i18n.js';

jest.mock('axios');

const routes = [
  {
    path: '/authenticate',
    name: 'authenticate',
    component: { template: '<div>Authenication Page</div>' },
  },
  {
    path: '/register',
    name: 'register',
    component: FormSignUp,
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

const mountComponent = async (routePath = '/register') => {
  router.push(routePath);
  await router.isReady();

  return mount(FormSignUp, {
    global: {
      plugins: [router, i18n],
    },
  });
};

describe('FormSignUp', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorage.clear();
  });

  test('should exist', async () => {
    const wrapper = await mountComponent();
    expect(wrapper.exists()).toBe(true);
  });

  test('should display form in English', async () => {
    i18n.global.locale = 'en';
    const wrapper = await mountComponent();
    await flushPromises();

    expect(wrapper.find('label[for="firstName"]').text()).toBe('First name');
    expect(wrapper.find('label[for="lastName"]').text()).toBe('Last name');
    expect(wrapper.find('label[for="email"]').text()).toBe('Email');
    expect(wrapper.find('label[for="password"]').text()).toBe('Password');
    expect(wrapper.find('label[for="nickName"]').text()).toBe('Nick name');
  });

  test('should display form in French', async () => {
    i18n.global.locale = 'fr';
    const wrapper = await mountComponent();
    await flushPromises();

    expect(wrapper.find('label[for="firstName"]').text()).toBe('Prènom');
    expect(wrapper.find('label[for="lastName"]').text()).toBe('Nom');
    expect(wrapper.find('label[for="email"]').text()).toBe('Email');
    expect(wrapper.find('label[for="password"]').text()).toBe('Mot de passe');
    expect(wrapper.find('label[for="nickName"]').text()).toBe('Pseudonyme');
  });

  const fillForm = async (wrapper, repeatPassword) => {
    await wrapper.find('#firstName').setValue('Test');
    await wrapper.find('#lastName').setValue('Test');
    await wrapper.find('#nickName').setValue('test');
    await wrapper.find('#email').setValue('test@example.com');
    await wrapper.find('#password').setValue('Azerty1!');
    await wrapper.find('#repeatPassword').setValue(repeatPassword);
    await wrapper.find('form').trigger('submit');
    await flushPromises();
  };

  test('should not register when the passwords differ', async () => {
    i18n.global.locale = 'fr';
    const wrapper = await mountComponent();
    await fillForm(wrapper, 'Azerty2!');

    expect(axios.post).not.toHaveBeenCalled();
    expect(wrapper.text()).toContain('Les deux mots de passe ne sont pas identiques.');

    await wrapper.find('#repeatPassword').setValue('Azerty1!');
    expect(wrapper.text()).not.toContain('Les deux mots de passe ne sont pas identiques.');
  });

  test('should register when the passwords match, without sending the confirmation', async () => {
    axios.post.mockResolvedValue({ data: {} });
    const wrapper = await mountComponent();
    await fillForm(wrapper, 'Azerty1!');

    expect(axios.post).toHaveBeenCalledTimes(1);
    expect(axios.post.mock.calls[0][1]).toEqual({
      firstName: 'Test', lastName: 'Test', nickName: 'test',
      email: 'test@example.com', password: 'Azerty1!',
    });
    expect(router.currentRoute.value.name).toBe('authenticate');
  });

  test.each([
    ['the account already exists', { response: { status: 409 } }, 'Cet e-mail ou ce pseudonyme est déjà utilisé.'],
    ['the API returns another error', { response: { status: 500 } }, "L'inscription a échoué."],
    ['the API is unreachable', new Error('Network Error'), "L'inscription a échoué."],
  ])('should stay on the form and show a message when %s', async (_, error, message) => {
    jest.spyOn(console, 'error').mockImplementation(() => {});
    i18n.global.locale = 'fr';
    axios.post.mockRejectedValueOnce(error);
    const wrapper = await mountComponent();
    await flushPromises();
    await fillForm(wrapper, 'Azerty1!');

    expect(wrapper.find('[role="alert"]').text()).toContain(message);
    expect(router.currentRoute.value.name).toBe('register');
    console.error.mockRestore();
  });

  test.each(['password', 'repeatPassword'])('should show and hide %s', async (id) => {
    const wrapper = await mountComponent();
    const input = wrapper.find(`#${id}`);
    const button = wrapper.find(`#${id} + button`);

    expect(input.attributes('type')).toBe('password');
    await button.trigger('click');
    expect(input.attributes('type')).toBe('text');
    await button.trigger('click');
    expect(input.attributes('type')).toBe('password');
    expect(axios.post).not.toHaveBeenCalled();
  });
});
