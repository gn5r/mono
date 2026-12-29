import type { PageLoad } from './$types';

type User = {
	id: number;
	name: string;
};

export const load: PageLoad = async ({ params, fetch }) => {
	if (params.slug === 'new') {
		return {
			isNew: true,
			user: {
				id: '',
				name: ''
			}
		};
	}
	const res = await fetch(`http://localhost:8080/users/${params.slug}`);
	const user = (await res.json()) as User;
	return {
		isNew: false,
		user
	};
};
