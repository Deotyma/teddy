import { mount } from '@vue/test-utils';
import axios from 'axios';
import flushPromises from 'flush-promises';
import AnnoncesMap from '../src/components/AnnoncesMap.vue';
import SearchBar from '../src/components/SearchBar.vue';
import i18n from '../src/i18n/i18n.js';

const mockPush = jest.fn();
const mockShown = new Set();
const mockMap = { addLayer: jest.fn(), setView: jest.fn(() => mockMap), fitBounds: jest.fn() };

jest.mock('axios');
jest.mock('vue-router', () => ({ useRouter: () => ({ push: mockPush }) }));
jest.mock('leaflet/dist/leaflet.css', () => ({}), { virtual: true });
jest.mock('leaflet', () => ({
  icon: jest.fn(),
  map: () => mockMap,
  tileLayer: () => ({ addTo: jest.fn() }),
  layerGroup: () => ({ clearLayers: () => mockShown.clear(), addLayer: (marker) => mockShown.add(marker) }),
  latLngBounds: (points) => points,
  marker: (point) => ({
    bindPopup(popup) { return { popup, getLatLng: () => point }; },
  }),
}));

const puzzle = { id: 7, title: '<img src=x onerror="alert(1)">', localityId: 1 };
const livre = { id: 8, title: 'Livre', localityId: 2 };
const localities = { 1: { latitude: 48.8, longitude: 2.3 }, 2: { latitude: 45.7, longitude: 4.8 } };
let answer;

const titles = () => [...mockShown].map(({ popup }) => popup.querySelector('h4').textContent);
const mountMap = async () => {
  const wrapper = mount(AnnoncesMap, { global: { plugins: [i18n] } });
  await flushPromises();
  return wrapper;
};
const search = async (wrapper, params) => {
  wrapper.findComponent(SearchBar).vm.$emit('search', params);
  await flushPromises();
};

beforeEach(() => {
  mockShown.clear();
  mockMap.setView.mockImplementation(() => mockMap);
  answer = () => Promise.resolve({ data: [puzzle, livre] });
  axios.get.mockImplementation((url, options) => {
    if (url.endsWith('/annonces')) return answer(options.params);
    const [, id] = url.match(/localities\/(\d+)$/) || [];
    return id ? Promise.resolve({ data: localities[id] }) : Promise.reject(new Error('Network Error'));
  });
  jest.spyOn(console, 'error').mockImplementation(() => {});
});

test('a title containing HTML is shown as text on the map', async () => {
  await mountMap();
  const { popup } = [...mockShown][0];
  expect(popup.querySelector('img')).toBeNull();
  expect(popup.querySelector('h4').textContent).toBe(puzzle.title);

  popup.querySelector('a').click();
  expect(mockPush).toHaveBeenCalledWith({ name: 'annonceDetail', params: { id: 7 } });
});

test('a search keeps only its results and moves the map to them', async () => {
  const wrapper = await mountMap();
  expect(mockShown.size).toBe(2);
  expect(mockMap.fitBounds).not.toHaveBeenCalled();

  answer = () => Promise.resolve({ data: [livre] });
  await search(wrapper, { q: 'livre' });
  expect(axios.get).toHaveBeenLastCalledWith(expect.stringMatching(/\/annonces$/), { params: { q: 'livre' } });
  expect(titles()).toEqual(['Livre']);
  expect(mockMap.fitBounds).toHaveBeenCalledWith([[45.7, 4.8]], expect.anything());
  expect(wrapper.find('[role="status"]').text()).toBe('1 annonce trouvée.');
});

test('a late answer does not replace the latest search', async () => {
  const wrapper = await mountMap();
  let late;
  answer = ({ q }) => (q === 'lent' ? new Promise((resolve) => { late = resolve; }) : Promise.resolve({ data: [livre] }));
  await search(wrapper, { q: 'lent' });
  await search(wrapper, { q: 'livre' });
  late({ data: [puzzle] });
  await flushPromises();
  expect(titles()).toEqual(['Livre']);
});

test('a failed search is explained and leaves no old marker', async () => {
  const wrapper = await mountMap();
  answer = () => Promise.reject(new Error('Network Error'));
  await search(wrapper, { q: 'livre' });
  expect(mockShown.size).toBe(0);
  expect(wrapper.find('[role="status"]').text()).toContain('ne marche pas');
});
