import axios from 'axios';
import { mount } from '@vue/test-utils';
import { createRouter, createMemoryHistory } from 'vue-router';
import flushPromises from 'flush-promises';
import FormSignIn from '../src/components/FormSignIn.vue';
import i18n from '../src/i18n/i18n.js';

jest.mock('axios');

const page = { template: '<div />' };
let router;

const mountComponent = async () => {
  router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/authenticate', name: 'authenticate', component: page },
      { path: '/register', name: 'register', component: page },
      { path: '/users/:id', name: 'user', component: page },
    ],
  });
  await router.push('/authenticate');
  return mount(FormSignIn, { global: { plugins: [router, i18n] } });
};

const submit = async (wrapper) => {
  await wrapper.find('#email').setValue('test@example.com');
  await wrapper.find('#password').setValue('Azerty1!');
  await wrapper.find('form').trigger('submit');
  await flushPromises();
};

describe('FormSignIn', () => {
  beforeEach(() => {
    localStorage.clear();
    i18n.global.locale = 'fr';
  });

  test('should show and hide the password', async () => {
    const wrapper = await mountComponent();
    const input = wrapper.find('#password');
    const button = wrapper.find('#password + button');

    expect(input.attributes('type')).toBe('password');
    await button.trigger('click');
    expect(input.attributes('type')).toBe('text');
    await button.trigger('click');
    expect(input.attributes('type')).toBe('password');
    expect(axios.post).not.toHaveBeenCalled();
  });

  test('should sign in and open the user page', async () => {
    axios.post.mockResolvedValueOnce({ data: { accessToken: 'token', userId: 4 } });
    const wrapper = await mountComponent();
    await submit(wrapper);

    expect(localStorage.getItem('accessToken')).toBe('token');
    expect(router.currentRoute.value.fullPath).toBe('/users/4');
    expect(wrapper.find('[role="alert"]').exists()).toBe(false);
  });

  test.each([
    ['the credentials are wrong', { response: { status: 401 } }, 'E-mail ou mot de passe incorrect.'],
    ['the API is unreachable', new Error('Network Error'), 'Connexion impossible pour le moment.'],
    ['there were too many attempts', { response: { status: 429 } }, 'Réessayez dans 15 minutes.'],
  ])('should stay on the form and show a message when %s', async (_, error, message) => {
    const log = jest.spyOn(console, 'error').mockImplementation(() => {});
    axios.post.mockRejectedValueOnce(error);
    const wrapper = await mountComponent();
    await submit(wrapper);
    log.mockRestore();

    expect(wrapper.find('[role="alert"]').text()).toContain(message);
    expect(localStorage.getItem('accessToken')).toBeNull();
    expect(router.currentRoute.value.name).toBe('authenticate');
  });
});
