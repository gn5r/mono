# mono

## クローン

```bash
git clone git@github.com:gn5r/mono.git
```

## 起動

- クローンしたリポジトリをVSCodeで開く
- F1 -> `Dev Containers: Reopen in Container`を選択

### 1. Database

```bash
cd mono-back
docker compose up -d
```

### 2. Backend

```bash
cd mono-back
mvn quarkus:dev
```

### 3. Frontend

```bash
cd mono-front
pnpm install
pnpm dev
```

http://localhost:5173/users

## テスト

### Backend

```bash
cd mono-back
mvn verify
```

### E2E

```bash
cd mono-e2e
pnpm install
pnpm test
pnpm report
```
