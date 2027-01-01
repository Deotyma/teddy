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
      { path: '/authenticate', name: 'authenticate', component: page },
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
  axios.get.mockImplementation((url) => Promise.resolve({ data: url.endsWith('/skills') ? [{ id: 5, label: 'Imiter' }] : [] }));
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
    await wrapper.find('#skill-5').setValue(true);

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
    [503, 'La ville ne peut pas être vérifiée'],
    [500, "L'annonce n'a pas pu être créée."],
  ])('should show a message on error %i and allow a new try', async (status, message) => {
    axios.post.mockRejectedValueOnce({ response: { status } });
    const wrapper = await mountForm(FormCreateAnnonce);
    await wrapper.find('#skill-5').setValue(true);
    await wrapper.find('form').trigger('submit');
    await flushPromises();

    expect(wrapper.find('[role="alert"]').text()).toContain(message);
    expect(wrapper.find('button[type="submit"]').element.disabled).toBe(false);
    expect(router.currentRoute.value.name).toBe('create');
  });
});

describe('FormCreateAnnonce fields', () => {
  const paris = { zipCode: '75001', cityCode: 'paris' };

  test('should offer a retry when the lists could not be loaded', async () => {
    axios.get.mockRejectedValue(new Error('Network Error'));
    const wrapper = await mountForm(FormCreateAnnonce);
    expect(wrapper.find('[role="status"]').text()).toContain("n'ont pas pu être chargées");

    axios.get.mockImplementation((url) => Promise.resolve({
      data: url.endsWith('/categories') ? [{ id: 2, categoryName: 'toy' }] : [{ id: 3, sharingMethodName: 'give' }],
    }));
    await wrapper.find('[role="status"] button').trigger('click');
    await flushPromises();
    expect(wrapper.find('[role="status"]').exists()).toBe(false);
    expect(wrapper.find('#categories').text()).toContain('toy');
    expect(wrapper.find('#sharingMethods').text()).toContain('give');
  });

  test('should ask to sign in again when the session has expired', async () => {
    axios.get.mockRejectedValue({ response: { status: 401 } });
    const wrapper = await mountForm(FormCreateAnnonce);
    expect(wrapper.find('[role="status"] a').attributes('href')).toBe('/authenticate');
  });

  test('should fill in the town of a full zip code and clear it when the code changes', async () => {
    axios.get.mockImplementation((url, options) => Promise.resolve({ data: options?.params?.zipCode.startsWith('75') ? [paris] : [] }));
    const wrapper = await mountForm(FormCreateAnnonce);
    const city = wrapper.find('#cityCode').element;

    await wrapper.find('#zipCode').setValue('75');
    await flushPromises();
    expect(city.value).toBe('');
    await wrapper.find('#zipCode').setValue('75001');
    await flushPromises();
    expect(city.value).toBe('paris');
    await wrapper.find('#zipCode').setValue('13');
    await flushPromises();
    expect(city.value).toBe('');
  });

  test('should let the user choose between the towns of a zip code', async () => {
    const towns = ['Condeissiat', 'Châtillon-sur-Chalaronne', 'Chanoz-Châtenay'].map((cityCode) => ({ zipCode: '01400', cityCode }));
    axios.get.mockImplementation((url, options) => Promise.resolve({ data: options ? towns : [] }));
    const wrapper = await mountForm(FormCreateAnnonce);
    const choices = () => wrapper.findAll('.locality-choices button').map((button) => button.text());

    await wrapper.find('#zipCode').setValue('01400');
    await flushPromises();
    expect(choices()).toHaveLength(3);
    await wrapper.find('#cityCode').setValue('chatillon');
    expect(choices()).toEqual(['Châtillon-sur-Chalaronne (01400)']);
    await wrapper.find('.locality-choices button').trigger('click');
    expect(wrapper.find('#cityCode').element.value).toBe('Châtillon-sur-Chalaronne');
    expect(choices()).toEqual([]);
  });

  test('should say when a zip code has no town', async () => {
    const wrapper = await mountForm(FormCreateAnnonce);
    await wrapper.find('#zipCode').setValue('99999');
    await flushPromises();
    expect(wrapper.find('#zipCodeHelp').text()).toBe('Aucune ville trouvée pour ce code postal.');
  });

  test('should let the town be typed', async () => {
    const wrapper = await mountForm(FormCreateAnnonce);
    expect(wrapper.find('#cityCode').attributes('readonly')).toBeUndefined();
    await wrapper.find('#cityCode').setValue('lyon');
    await wrapper.find('#zipCode').setValue('69001');
    await flushPromises();
    expect(wrapper.find('#cityCode').element.value).toBe('lyon');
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
