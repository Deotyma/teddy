import { mount } from '@vue/test-utils';
import axios from 'axios';
import flushPromises from 'flush-promises';
import FormCreateAnnonce from '../src/components/FormCreateAnnonce.vue';
import FormUpdateAnnonce from '../src/components/FormUpdateAnnonce.vue';
import Annonce from '../src/components/Annonce.vue';
import AnnonceDetail from '../src/components/AnnonceDetail.vue';
import HomeView from '../src/views/HomeView.vue';
import i18n from '../src/i18n/i18n.js';

jest.mock('axios');
jest.mock('vue-router', () => ({
  RouterLink: { template: '<a><slot/></a>' },
  useRouter: () => ({ push: jest.fn() }),
  useRoute: () => ({ params: { id: '8' } }),
}));

const skills = ['Communiquer', 'Imiter', 'Motricité fine', 'Interagir'].map((label, index) => ({ id: index + 1, label }));
const perles = { id: 8, title: 'Perles', textAnnonce: 'Perles en bois', skills: [skills[1], skills[2]] };
const ballon = { id: 9, title: 'Ballon', textAnnonce: 'Ballon rouge', skills: [] };

const mountPage = async (component, props) => {
  const wrapper = mount(component, {
    props,
    global: { plugins: [i18n], stubs: { RouterLink: { template: '<a><slot/></a>' } } },
  });
  await flushPromises();
  return wrapper;
};
const box = (wrapper, id) => wrapper.find(`#skill-${id}`);
const submitButton = (wrapper) => wrapper.find('button[type="submit"]').element;

beforeEach(() => {
  i18n.global.locale = 'fr';
  localStorage.setItem('accessToken', 'jeton');
  axios.defaults = { headers: { common: {} } };
  axios.post.mockResolvedValue({});
  axios.patch.mockResolvedValue({});
  axios.get.mockImplementation((url, options) => {
    if (url.endsWith('/skills')) return Promise.resolve({ data: skills });
    if (url.endsWith('/annonces')) return Promise.resolve({ data: options?.params?.skillId ? [perles] : [perles, ballon] });
    if (/\/annonces\/\w+$/.test(url) && !url.endsWith('lastest')) return Promise.resolve({ data: perles });
    return Promise.resolve({ data: [] });
  });
});

test('the skills are listed and the chosen ids are sent', async () => {
  const wrapper = await mountPage(FormCreateAnnonce);
  expect(wrapper.find('fieldset').text()).toContain('Motricité fine');
  await box(wrapper, 3).setValue(true);
  await box(wrapper, 1).setValue(true);
  await wrapper.find('form').trigger('submit');
  expect(axios.post.mock.calls[0][1].getAll('skillIds')).toEqual(['3', '1']);
});

test('an annonce cannot be published without a skill', async () => {
  const wrapper = await mountPage(FormCreateAnnonce);
  expect(submitButton(wrapper).disabled).toBe(true);
  await box(wrapper, 2).setValue(true);
  expect(submitButton(wrapper).disabled).toBe(false);
  await box(wrapper, 2).setValue(false);
  expect(submitButton(wrapper).disabled).toBe(true);
});

test('the fourth box is blocked until one is unchecked', async () => {
  const wrapper = await mountPage(FormCreateAnnonce);
  for (const id of [1, 2, 3]) {
    expect(box(wrapper, 4).element.disabled).toBe(false);
    await box(wrapper, id).setValue(true);
  }
  expect(box(wrapper, 4).element.disabled).toBe(true);
  expect(box(wrapper, 1).element.disabled).toBe(false);
  await box(wrapper, 1).setValue(false);
  expect(box(wrapper, 4).element.disabled).toBe(false);
});

test('the update form starts from the skills of the annonce', async () => {
  window.history.pushState({}, '', '/update/8');
  const wrapper = await mountPage(FormUpdateAnnonce);
  expect([1, 2, 3, 4].filter((id) => box(wrapper, id).element.checked)).toEqual([2, 3]);
  await box(wrapper, 2).setValue(false);
  await wrapper.find('form').trigger('submit');
  expect(axios.patch.mock.calls[0][1].getAll('skillIds')).toEqual(['3']);
});

test('the card and the detail show the skills', async () => {
  const card = await mountPage(Annonce, { annonceData: perles, imgSrc: () => '' });
  expect(card.findAll('.badge').map((badge) => badge.text())).toEqual(['Imiter', 'Motricité fine']);
  const detail = await mountPage(AnnonceDetail);
  expect(detail.text()).toContain('Motricité fine');
});

test('the home page filters by skill, then shows everything again', async () => {
  const wrapper = await mountPage(HomeView);
  expect(wrapper.find('#skillFilter option').text()).toBe('Toutes les compétences');
  expect(wrapper.text()).toContain('Ballon');

  await wrapper.find('#skillFilter').setValue(3);
  await flushPromises();
  expect(axios.get).toHaveBeenLastCalledWith(expect.stringMatching(/\/annonces$/), { params: { skillId: 3 } });
  expect(wrapper.text()).not.toContain('Ballon');

  await wrapper.find('#skillFilter').setValue(null);
  await flushPromises();
  expect(wrapper.text()).toContain('Ballon');
});

test('the annonces are still shown when the skills cannot be loaded', async () => {
  const log = jest.spyOn(console, 'error').mockImplementation(() => {});
  const get = axios.get.getMockImplementation();
  axios.get.mockImplementation((url) => (url.endsWith('/skills') ? Promise.reject(new Error('Network Error')) : get(url)));
  const wrapper = await mountPage(HomeView);
  expect(wrapper.text()).toContain('Perles');
  expect(wrapper.find('#skillFilter').exists()).toBe(false);
  log.mockRestore();
});
