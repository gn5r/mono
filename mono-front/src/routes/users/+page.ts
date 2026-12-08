import type { PageLoad } from './$types';

type User = {
	id: string;
	name: string;
};

type UsersResponse = {
	first: number;
	prev: number | null;
	next: number | null;
	last: number;
	pages: number;
	items: number;
	data: User[];
};

export const load: PageLoad = async ({ url, fetch }) => {
	console.debug('load');

	const id = url.searchParams.get('id') ?? '';
	const name = url.searchParams.get('name') ?? '';
	const sort = url.searchParams.get('sort') ?? 'id';
	const page = url.searchParams.get('page') ?? '1';

	const params = new URLSearchParams({ _sort: sort, _page: page });

	if (id) params.set('id', id);
	if (name) params.set('name:contains', name);

	const res = await fetch(`http://localhost:3000/users?${params.toString()}`);
	const result = (await res.json()) as UsersResponse;
	console.debug(result);

	return {
		users: result.data,
		current: Number(page),
		prev: result.prev,
		next: result.next,
		pages: result.pages,
		items: result.items,
		sort: sort
	};
};
