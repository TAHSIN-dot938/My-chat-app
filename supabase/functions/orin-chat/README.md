# ORIN AI Edge Function

The `orin-chat` function is deployed with JWT verification enabled. It uses the signed-in Horizon user's Supabase Auth session and the ORIN tables protected by RLS.

## Required Edge Function secrets

Set these in Supabase Dashboard → Edge Functions → Secrets:

- `ORIN_AI_API_KEY`: API key from the AI provider selected for this project.
- `ORIN_AI_MODEL`: model identifier supported by that provider.

Optional:

- `ORIN_AI_BASE_URL`: provider's OpenAI-compatible API base URL. If omitted, the function uses `https://api.openai.com/v1`.

The provider must support the OpenAI Chat Completions request format at `/chat/completions`. Do not put provider credentials in the Android app, GitHub source, or any public client configuration.

## Request

POST to `/functions/v1/orin-chat` with the signed-in user's Supabase JWT and publishable key:

```json
{
  "message": "Hello, ORIN",
  "conversation_id": null
}
```

Pass an existing conversation UUID to continue it, or `null` to create a new private conversation.

The function validates the user's session, checks conversation ownership, reads only that user's recent messages and memories, calls the configured AI provider, then stores both sides of the exchange under the authenticated user.

## Current limitation

The function is deployed, but it will return `AI_PROVIDER_NOT_CONFIGURED` until the two required secrets above are set. No provider key is committed to this repository.
