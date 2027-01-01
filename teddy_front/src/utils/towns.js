const normalize = (city) => city.normalize('NFD').replace(/[\u0300-\u036f]/g, '')
    .toLowerCase().replace(/[^a-z0-9]+/g, ' ').trim();

// Outre-mer : le département s'écrit avec trois chiffres (974)
const department = (zipCode) => zipCode.slice(0, /^9[78]/.test(zipCode) ? 3 : 2);

// "vitry sur seine" -> "Vitry Sur Seine" ; un nom déjà bien écrit ne change pas
const withCapitals = (city) => (city === city.toLowerCase()
    ? city.replace(/(^|[\s'-])\p{L}/gu, (start) => start.toUpperCase()) : city);

// Une ville par choix, même si elle a plusieurs codes postaux (Paris) ou
// plusieurs orthographes. Le département sépare les villes du même nom.
export function groupTowns(localities) {
    const towns = new Map();
    localities.forEach(({ id, cityCode, zipCode }) => {
        const key = `${normalize(cityCode)} ${department(zipCode)}`;
        const town = towns.get(key) || { key, ids: [], zipCodes: [], name: normalize(cityCode), label: `${withCapitals(cityCode)} (${department(zipCode)})` };
        town.ids.push(id);
        town.zipCodes.push(zipCode);
        towns.set(key, town);
    });
    return [...towns.values()].sort((a, b) => a.label.localeCompare(b.label, 'fr'));
}

// Même règle que l'API : un nombre est le début d'un code postal, un mot est le début d'un mot du nom
export function suggestTowns(towns, text, max = 8) {
    const words = normalize(text).split(' ').filter(Boolean);
    if (!words.length) {
        return [];
    }
    return towns.filter(({ name, zipCodes }) => words.every((word) => (/^\d+$/.test(word)
        ? zipCodes.some((zipCode) => zipCode.startsWith(word))
        : ` ${name}`.includes(` ${word}`)))).slice(0, max);
}
