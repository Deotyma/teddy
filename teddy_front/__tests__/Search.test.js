import { mount } from '@vue/test-utils';
import axios from 'axios';
import flushPromises from 'flush-promises';
import SearchBar from '../src/components/SearchBar.vue';
import HomeView from '../src/views/HomeView.vue';
import { groupTowns, suggestTowns } from '../src/utils/towns';
import i18n from '../src/i18n/i18n.js';

jest.mock('axios');
jest.mock('vue-router', () => ({ RouterLink: { template: '<a><slot/></a>' } }));

const criteria = {
  localities: [
    { id: 1, cityCode: 'paris', zipCode: '75001' },
    { id: 2, cityCode: 'Paris', zipCode: '75012' },
    { id: 3, cityCode: 'lyon', zipCode: '69001' },
  ],
  categories: [{ id: 1, categoryName: 'educational material' }, { id: 2, categoryName: 'Montessori' }],
  sharingMethods: [{ id: 3, sharingMethodName: 'give' }],
  skills: [{ id: 5, label: 'Imiter' }],
};
const perles = { id: 8, title: 'Perles', textAnnonce: 'Perles en bois', skills: [] };
const ballon = { id: 9, title: 'Ballon', textAnnonce: 'Ballon rouge', skills: [] };

const mountPage = async (component) => {
  const wrapper = mount(component, {
    global: { plugins: [i18n], stubs: { RouterLink: { template: '<a><slot/></a>' } } },
  });
  await flushPromises();
  return wrapper;
};
const options = (wrapper, id) => wrapper.findAll(`#${id} option`).map((option) => option.text());
const submit = async (wrapper) => {
  await wrapper.find('form').trigger('submit');
  await flushPromises();
};

beforeEach(() => {
  i18n.global.locale = 'fr';
  axios.get.mockImplementation((url, { params } = {}) => Promise.resolve({
    data: url.endsWith('/criteria') ? criteria : Object.keys(params).length ? [perles] : [perles, ballon],
  }));
});

test('the choices are in French', async () => {
  const wrapper = await mountPage(SearchBar);
  expect(options(wrapper, 'searchMethod')).toEqual(["Tous les types d'annonce", 'Don']);
  expect(options(wrapper, 'searchCategory')).toEqual(["Tous les types d'objet", 'Matériel éducatif', 'Montessori']);
  expect(options(wrapper, 'searchSkill')).toEqual(['Toutes les compétences', 'Imiter']);
});

test('only the chosen criteria are sent, then cleared', async () => {
  const wrapper = await mountPage(SearchBar);
  await submit(wrapper);
  await wrapper.find('input').setValue('  puzzle ');
  await wrapper.find('#searchTown').setValue('Paris (75)');
  await wrapper.find('#searchSkill').setValue(5);
  expect(wrapper.emitted('search')).toHaveLength(1); // rien ne part avant "Chercher"
  await submit(wrapper);
  await wrapper.find('button[type="button"]').trigger('click');
  expect(wrapper.emitted('search')).toEqual([[{}], [{ q: 'puzzle', localityId: '1,2', skillId: 5 }], [{}]]);
  expect(wrapper.find('input').element.value).toBe('');
});

test('towns with the same name stay apart', () => {
  const towns = groupTowns([
    { id: 1, cityCode: 'Saint-Denis', zipCode: '93200' },
    { id: 2, cityCode: 'saint denis', zipCode: '93210' },
    { id: 3, cityCode: 'Saint-Denis', zipCode: '97400' },
  ]);
  expect(towns.map(({ label, ids }) => [label, ids])).toEqual([['Saint-Denis (93)', [1, 2]], ['Saint-Denis (974)', [3]]]);
});

test('a town is suggested by name or zip code, without accents', () => {
  const towns = groupTowns([...criteria.localities, { id: 4, cityCode: 'Créteil', zipCode: '94000' }, { id: 5, cityCode: 'vitry sur seine', zipCode: '94400' }]);
  const labels = (text) => suggestTowns(towns, text).map(({ label }) => label);
  expect(labels('cret')).toEqual(['Créteil (94)']);
  expect(labels('75012')).toEqual(['Paris (75)']);
  expect(labels('94')).toEqual(['Créteil (94)', 'Vitry Sur Seine (94)']);
  expect(labels('Vitry-sur')).toEqual(['Vitry Sur Seine (94)']);
  expect(labels('is')).toEqual([]);
  expect(labels(' ')).toEqual([]);
});

test('any town or zip code can be typed, even without a suggestion', async () => {
  const wrapper = await mountPage(SearchBar);
  await wrapper.find('#searchTown').setValue(' Grenoble ');
  expect(wrapper.findAll('[role="option"]')).toHaveLength(0);
  await submit(wrapper);
  expect(wrapper.emitted('search')).toEqual([[{ place: 'Grenoble' }]]);
});

test('a suggestion can be chosen with the mouse or the keyboard', async () => {
  const wrapper = await mountPage(SearchBar);
  const input = wrapper.find('#searchTown');
  await input.setValue('pa');
  await wrapper.find('[role="option"]').trigger('mousedown');
  expect(input.element.value).toBe('Paris (75)');
  expect(wrapper.findAll('[role="option"]')).toHaveLength(0);

  await input.setValue('69');
  await input.trigger('keydown', { key: 'ArrowDown' });
  await input.trigger('keydown', { key: 'Enter' });
  expect(input.element.value).toBe('Lyon (69)');
  await submit(wrapper);
  expect(wrapper.emitted('search')).toEqual([[{ localityId: '3' }]]);
});

test('the home page shows the results, then everything again', async () => {
  const wrapper = await mountPage(HomeView);
  expect(wrapper.text()).toContain('Ballon');
  await wrapper.find('#searchMethod').setValue(3);
  await submit(wrapper);
  expect(axios.get).toHaveBeenLastCalledWith(expect.stringMatching(/\/annonces$/), { params: { sharingMethodId: 3 } });
  expect(wrapper.text()).not.toContain('Ballon');
  expect(wrapper.find('[role="status"]').text()).toBe('1 annonce trouvée.');

  await wrapper.find('form button[type="button"]').trigger('click');
  await flushPromises();
  expect(wrapper.text()).toContain('Ballon');
});

test('the annonces and the text search still work without the lists', async () => {
  const log = jest.spyOn(console, 'error').mockImplementation(() => {});
  const get = axios.get.getMockImplementation();
  axios.get.mockImplementation((url, config) => (url.endsWith('/criteria') ? Promise.reject(new Error('Network Error')) : get(url, config)));
  const wrapper = await mountPage(HomeView);
  expect(wrapper.text()).toContain('Ballon');
  expect(wrapper.find('select').exists()).toBe(false);
  await wrapper.find('input').setValue('perles');
  await submit(wrapper);
  expect(wrapper.text()).not.toContain('Ballon');
  log.mockRestore();
});
