import axios from 'axios';
import { mount } from '@vue/test-utils';
import { createRouter, createMemoryHistory } from 'vue-router';
import flushPromises from 'flush-promises';
import FormCreateAnnonce from '../src/components/FormCreateAnnonce.vue';
import FormUpdateAnnonce from '../src/components/FormUpdateAnnonce.vue';
import i18n from '../src/i18n/i18n.js';

jest.mock('axios');

const page = { template: '<div />' };
const photo = new File(['x'], 'photo.png', { type: 'image/png' });
let router;
let log;

const mountForm = async (component) => {
  router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/create', name: 'create', component: page },
      { path: '/users/:id', name: 'user', component: page },
    ],
  });
  await router.push('/create');
  const wrapper = mount(component, { global: { plugins: [router, i18n] } });
  await flushPromises();
  const input = wrapper.find('#photoLink');
  Object.defineProperty(input.element, 'files', { value: [photo] });
  await input.trigger('change');
  return wrapper;
};

beforeEach(() => {
  log = jest.spyOn(console, 'error').mockImplementation(() => {});
  i18n.global.locale = 'fr';
  axios.defaults = { headers: { common: {} } };
  axios.get.mockResolvedValue({ data: [] });
  localStorage.setItem('accessToken', 'token');
  localStorage.setItem('userId', '4');
});

afterEach(() => {
  log.mockRestore();
  localStorage.clear();
});

describe('FormCreateAnnonce', () => {
  test('should send the annonce only once, then open the user page', async () => {
    let answer;
    axios.post.mockReturnValueOnce(new Promise((resolve) => { answer = resolve; }));
    const wrapper = await mountForm(FormCreateAnnonce);

    await wrapper.find('form').trigger('submit');
    await wrapper.find('form').trigger('submit');
    expect(axios.post).toHaveBeenCalledTimes(1);
    expect(axios.post.mock.calls[0][1].getAll('photoLink')).toEqual([photo]);
    expect(wrapper.find('button[type="submit"]').element.disabled).toBe(true);

    answer({});
    await flushPromises();
    expect(router.currentRoute.value.fullPath).toBe('/users/4');
  });

  test.each([
    [404, 'Ville introuvable.'],
    [400, 'Vérifiez que tous les champs sont remplis'],
    [401, 'Votre session a expiré.'],
    [500, "L'annonce n'a pas pu être créée."],
  ])('should show a message on error %i and allow a new try', async (status, message) => {
    axios.post.mockRejectedValueOnce({ response: { status } });
    const wrapper = await mountForm(FormCreateAnnonce);
    await wrapper.find('form').trigger('submit');
    await flushPromises();

    expect(wrapper.find('[role="alert"]').text()).toContain(message);
    expect(wrapper.find('button[type="submit"]').element.disabled).toBe(false);
    expect(router.currentRoute.value.name).toBe('create');
  });
});

describe('FormUpdateAnnonce', () => {
  test('should send the new photo under the name the API expects', async () => {
    axios.patch.mockResolvedValueOnce({});
    const wrapper = await mountForm(FormUpdateAnnonce);
    await wrapper.find('form').trigger('submit');
    await flushPromises();

    expect(axios.patch.mock.calls[0][1].get('photoLink')).toBe(photo);
  });
});
