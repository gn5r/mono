<script lang="ts">
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import { SvelteURLSearchParams } from 'svelte/reactivity';
	import type { PageProps } from './$types';

	let { data }: PageProps = $props();

	function generateLink(values: Record<string, string | number>) {
		const params = new SvelteURLSearchParams(page.url.search);
		for (const [k, v] of Object.entries(values)) {
			params.set(k, String(v));
		}
		return resolve(`/users?${params.toString()}`);
	}

	function generateSortkey(target: string) {
		return data.sort === target ? `-${target}` : target;
	}

	function generateSortIcon(target: string) {
		if (data.sort === target) return '▲';
		if (data.sort === `-${target}`) return '▼';
		return '';
	}
</script>

<h1>ユーザー検索画面</h1>
<form method="GET">
	<div>
		<label for="search-id">ユーザーID</label>
		<input type="text" id="search-id" name="id" value={page.url.searchParams.get('id')} />
	</div>
	<div>
		<label for="search-name">ユーザー名</label>
		<input type="text" id="search-name" name="name" value={page.url.searchParams.get('name')} />
	</div>
	<div>
		<input type="hidden" name="sort" value={page.url.searchParams.get('sort') ?? data.sort} />
		<button type="submit">検索</button>
		<a href={resolve('/users/[slug]', { slug: 'new' })}>新規登録</a>
	</div>
</form>
<table border="1">
	<thead>
		<tr>
			<th>
				<a href={generateLink({ sort: generateSortkey('id') })}>
					ユーザーID {generateSortIcon('id')}
				</a>
			</th>
			<th>
				<a href={generateLink({ sort: generateSortkey('name') })}>
					ユーザー名 {generateSortIcon('name')}
				</a>
			</th>
		</tr>
	</thead>
	<tbody>
		{#each data.users as user (user.id)}
			<tr>
				<td>
					<a href={resolve('/users/[slug]', { slug: String(user.id) })}>{user.id}</a>
				</td>
				<td>{user.name}</td>
			</tr>
		{:else}
			<tr>
				<td colspan="2">該当するユーザーが見つかりませんでした</td>
			</tr>
		{/each}
	</tbody>
</table>
<nav>
	{#if data.prev}
		<a href={generateLink({ page: data.prev })}>前へ</a>
	{:else}
		<span>前へ</span>
	{/if}

	{#each Array.from({ length: data.pages }, (_, i) => i + 1) as page (page)}
		{#if page === data.current}
			<span aria-current="page">{page}</span>
		{:else}
			<a href={generateLink({ page: page })}>{page}</a>
		{/if}
	{/each}

	{#if data.next}
		<a href={generateLink({ page: data.next })}>次へ</a>
	{:else}
		<span>次へ</span>
	{/if}
</nav>
