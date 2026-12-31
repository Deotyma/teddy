import { mount, RouterLinkStub } from '@vue/test-utils';
import LegalNotice from '../src/views/LegalNotice.vue';
import PrivacyPolicy from '../src/views/PrivacyPolicy.vue';
import SiteRules from '../src/views/SiteRules.vue';
import SiteFooter from '../src/components/SiteFooter.vue';
import { siteInfo, show, reportLink } from '../src/legal/siteInfo';

const global = { stubs: { RouterLink: RouterLinkStub } };

describe('Pages légales', () => {
  it('signale les champs vides au lieu de les cacher', () => {
    expect(show('hostName', { hostName: '' })).toBe('[À compléter : nom de l\'hébergeur]');
    expect(show('hostName', { hostName: 'Exemple' })).toBe('Exemple');
  });

  it('affiche les trois pages sans valeur manquante', () => {
    for (const page of [LegalNotice, PrivacyPolicy, SiteRules]) {
      const text = mount(page, { global }).text();
      expect(text).toContain(show('contactEmail'));
      expect(text).not.toMatch(/undefined|null/);
      expect(text).toContain(siteInfo.lastUpdate);
    }
  });

  it('relie les pages dans le pied de page', () => {
    const links = mount(SiteFooter, { global }).findAllComponents(RouterLinkStub).map((l) => l.props('to'));
    expect(links).toEqual(['/regles', '/confidentialite', '/mentions-legales', '/regles#signaler']);
  });

  it('prépare le signalement avec l\'adresse de l\'annonce', () => {
    expect(reportLink('https://x.test/1', { contactEmail: '' })).toBeNull();
    const link = reportLink('https://x.test/annonce-detail/1?a=b&c=d', { contactEmail: 'contact@x.test' });
    expect(link.startsWith('mailto:contact@x.test?')).toBe(true);
    expect(new URL(link).searchParams.get('body')).toContain('https://x.test/annonce-detail/1?a=b&c=d');
  });
});
