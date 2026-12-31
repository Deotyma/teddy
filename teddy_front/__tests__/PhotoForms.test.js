import { mount } from '@vue/test-utils';
import axios from 'axios';
import flushPromises from 'flush-promises';
import FormCreateAnnonce from '../src/components/FormCreateAnnonce.vue';
import FormUpdateAnnonce from '../src/components/FormUpdateAnnonce.vue';
import FormSignIn from '../src/components/FormSignIn.vue';
import i18n from '../src/i18n/i18n.js';
import { imgSrc } from '../src/utils/imgSrc';

jest.mock('axios');
jest.mock('vue-router', () => ({
  RouterLink: { template: '<a><slot/></a>' },
  useRouter: () => ({ push: jest.fn() }),
}));

const photo = new File(['x'], 'photo.png', { type: 'image/png' });

const mountForm = async (component) => {
  axios.get.mockResolvedValue({ data: [] });
  axios.defaults = { headers: { common: {} } };
  const wrapper = mount(component, { global: { plugins: [i18n] } });
  await flushPromises();
  return wrapper;
};

const choosePhoto = async (wrapper) => {
  const input = wrapper.find('#photoLink');
  Object.defineProperty(input.element, 'files', { value: [photo] });
  await input.trigger('change');
};

beforeEach(() => localStorage.setItem('accessToken', 'jeton'));

test('an annonce without photo is sent without photo field', async () => {
  axios.post.mockResolvedValue({});
  const wrapper = await mountForm(FormCreateAnnonce);
  await wrapper.find('form').trigger('submit');
  expect(axios.post.mock.calls[0][1].has('photoLink')).toBe(false);
});

test('the photo of a new annonce is sent', async () => {
  axios.post.mockResolvedValue({});
  const wrapper = await mountForm(FormCreateAnnonce);
  await choosePhoto(wrapper);
  await wrapper.find('form').trigger('submit');
  expect(axios.post.mock.calls[0][1].get('photoLink').name).toBe('photo.png');
});

test('a new photo is sent under the name the API expects', async () => {
  axios.patch.mockResolvedValue({});
  const wrapper = await mountForm(FormUpdateAnnonce);
  await choosePhoto(wrapper);
  await wrapper.find('form').trigger('submit');
  expect(axios.patch.mock.calls[0][1].get('photoLink').name).toBe('photo.png');
});

test('an annonce without photo shows the site image', () => {
  expect(imgSrc(null)).not.toContain('null');
});

test.each([[401, 'incorrect'], [429, '15 minutes'], [500, 'impossible']])(
  'sign in explains error %i', async (status, text) => {
    axios.post.mockRejectedValue({ response: { status } });
    const wrapper = await mountForm(FormSignIn);
    await wrapper.find('#email').setValue('a@test.invalid');
    await wrapper.find('#password').setValue('Azerty1!');
    await wrapper.find('form').trigger('submit');
    await flushPromises();
    expect(wrapper.find('[role=alert]').text()).toContain(text);
  });
