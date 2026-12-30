import { mount } from '@vue/test-utils';
import axios from 'axios';
import flushPromises from 'flush-promises';
import AnnoncesMap from '../src/components/AnnoncesMap.vue';

const mockPush = jest.fn();
const mockBindPopup = jest.fn();

jest.mock('axios');
jest.mock('vue-router', () => ({ useRouter: () => ({ push: mockPush }) }));
jest.mock('leaflet/dist/leaflet.css', () => ({}), { virtual: true });
jest.mock('leaflet', () => {
  const map = { addLayer: jest.fn() };
  map.setView = () => map;
  return {
    icon: jest.fn(),
    map: () => map,
    tileLayer: () => ({ addTo: jest.fn() }),
    marker: () => ({ bindPopup: (...args) => mockBindPopup(...args) }),
  };
});

test('a title containing HTML is shown as text on the map', async () => {
  const title = '<img src=x onerror="alert(1)">';
  axios.get
    .mockResolvedValueOnce({ data: [{ id: 7, title, localityId: 1 }] })
    .mockResolvedValueOnce({ data: { latitude: 48.8, longitude: 2.3 } });

  mount(AnnoncesMap);
  await flushPromises();

  const popup = mockBindPopup.mock.calls[0][0];
  expect(popup.querySelector('img')).toBeNull();
  expect(popup.querySelector('h4').textContent).toBe(title);

  popup.querySelector('a').click();
  expect(mockPush).toHaveBeenCalledWith({ name: 'annonceDetail', params: { id: 7 } });
});
