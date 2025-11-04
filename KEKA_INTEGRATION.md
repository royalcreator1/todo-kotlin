# Keka API Integration Guide

## Configuration Required

### 1. Keka API Configuration

Update `app/src/main/java/com/todo/app/data/keka/KekaApiClient.kt`:

```kotlin
private const val BASE_URL = "https://your-keka-instance.keka.com/api/v1/"
```

Replace with your actual Keka API base URL.

### 2. Keka API Endpoints

The following endpoints are used (update based on your Keka API documentation):

- `POST /auth/login` - Email/password authentication
- `GET /goals` - Fetch goals/objectives
- `GET /objectives` - Fetch objectives (alternative endpoint)
- `POST /auth/refresh` - Refresh authentication token

**Note**: You may need to adjust the API endpoints in `KekaApiService.kt` based on your Keka API version and documentation.

### 3. Microsoft Azure AD Configuration

Update `app/src/main/java/com/todo/app/data/auth/MicrosoftAuthHelper.kt`:

```kotlin
private val clientId = "YOUR_AZURE_CLIENT_ID"
private val authority = "https://login.microsoftonline.com/YOUR_TENANT_ID"
private val scopes = listOf("User.Read", "openid", "profile", "email")
```

**Steps to get Azure AD credentials:**

1. Go to [Azure Portal](https://portal.azure.com)
2. Navigate to **Azure Active Directory** > **App registrations**
3. Create a new app registration or use existing one
4. Copy the **Application (client) ID**
5. Copy your **Tenant ID**
6. Configure redirect URI: `msal<YOUR_CLIENT_ID>://auth`
7. Add API permissions: `User.Read`, `openid`, `profile`, `email`

### 4. Android Manifest Configuration

Add redirect URI scheme to `AndroidManifest.xml`:

```xml
<activity
    android:name="com.microsoft.identity.client.BrowserTabActivity">
    <intent-filter>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.DEFAULT" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data android:scheme="msal<YOUR_CLIENT_ID>" android:host="auth" />
    </intent-filter>
</activity>
```

### 5. Keka API Authentication

Keka API typically requires:
- API Key (for server-to-server)
- OR OAuth2 token (for user authentication)

Update the authentication method in `KekaApiService.kt` based on your Keka setup.

### 6. Microsoft Token Exchange

If Keka requires a different authentication method for Microsoft SSO, you may need to:
1. Exchange Microsoft token for Keka token
2. Use Microsoft token as bearer token directly
3. Implement a custom authentication flow

Update `AuthRepository.loginWithMicrosoftToken()` accordingly.

## Features Implemented

✅ Email/Password login  
✅ Microsoft SSO authentication  
✅ Secure credential storage (DataStore)  
✅ Keka goals/objectives fetching  
✅ Objectives display screen  
✅ Import objectives button in Todo screen  
✅ Token refresh mechanism  
✅ Error handling and loading states  

## Testing

1. **Email/Password Login:**
   - Enter your Keka email and password
   - Click "Sign In"
   - Should authenticate and navigate to Todo screen

2. **Microsoft SSO:**
   - Click "Sign in with Microsoft"
   - Complete Microsoft authentication
   - Should authenticate with Keka using Microsoft token

3. **Import Objectives:**
   - From Todo screen, click the download icon (top right)
   - Should navigate to Keka Goals screen
   - Should display all objectives from Keka

## Troubleshooting

- **API Errors**: Check Keka API base URL and endpoint paths
- **Microsoft SSO**: Verify Azure AD app registration and redirect URI
- **Token Issues**: Check token expiration and refresh logic
- **Network Errors**: Verify internet permission and API connectivity

