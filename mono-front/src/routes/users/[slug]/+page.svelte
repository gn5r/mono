<script lang="ts">
	import { resolve } from '$app/paths';
	import { goto } from '$app/navigation';
	import type { PageProps } from './$types';

	let { data }: PageProps = $props();
	let id = $state('');
	let name = $derived(data.user.name);
	const API_URL = 'http://localhost:8080/users';

	async function handleCreate() {
		if (confirm('登録しますか？')) {
			const res = await fetch(`${API_URL}`, {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify({ id, name })
			});
			if (res.ok) {
				alert('登録しました');
				await goto(resolve('/users'));
			} else {
				alert('登録に失敗しました');
			}
		}
	}

	async function handleUpdate() {
		if (confirm('更新しますか？')) {
			const res = await fetch(`${API_URL}/${data.user.id}`, {
				method: 'PUT',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify({ name })
			});
			if (res.ok) {
				alert('更新しました');
			} else {
				alert('更新に失敗しました');
			}
		}
	}

	async function handleDelete() {
		if (confirm('削除しますか？')) {
			const res = await fetch(`${API_URL}/${data.user.id}`, {
				method: 'DELETE',
				headers: { 'Content-Type': 'application/json' }
			});
			if (res.ok) {
				alert('削除しました');
				await goto(resolve('/users'));
			} else {
				alert('削除に失敗しました');
			}
		}
	}
</script>

<form onsubmit={(e) => e.preventDefault()}>
	<div>
		{#if data.isNew}
			<label for="user-id">ユーザーID</label>
			<input type="text" id="user-id" name="id" bind:value={id} required />
		{:else}
			<span>ユーザーID</span>
			<span id="user-id">{data.user.id}</span>
		{/if}
	</div>
	<div>
		<label for="user-name">ユーザー名</label>
		<input type="text" id="user-name" name="name" bind:value={name} required />
	</div>
	<div>
		{#if data.isNew}
			<button type="button" onclick={handleCreate}>登録</button>
		{:else}
			<button type="button" onclick={handleUpdate}>更新</button>
			<button type="button" onclick={handleDelete}>削除</button>
		{/if}
		<a href={resolve('/users')}>戻る</a>
	</div>
</form>
