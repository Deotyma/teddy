import noPhoto from '../assets/images/teddy-little-square.png';

// La photo d'une annonce, ou l'ourson du site si elle n'en a pas.
export function imgSrc(photoLink) {
    return photoLink ? `${import.meta.env.VITE_IMG_BASE_URL}/${photoLink}` : noPhoto;
}
