# ❓ FAQ: AWS Costs for Signed URLs

## Question: Do I Need to Pay AWS for Using Signed URLs?

**NO! You pay nothing to AWS.** ✅

## Why Not?

You're using **MinIO**, not AWS S3:
- **MinIO** = Open-source storage server you host yourself
- **AWS SDK** = Free Java library that works with any S3-compatible service
- **Signing** = Happens locally on your server

## The Stack

```
┌─────────────────────────────────────────┐
│  Your Media Service (Java Spring Boot) │  ← Running on your server
│  └── AWS SDK (free library)            │  ← Just Java code
│      └── S3Presigner (free)            │  ← Cryptographic signing
└─────────────────────────────────────────┘
              ↓ (signs URL locally)
┌─────────────────────────────────────────┐
│  MinIO (Your storage server)            │  ← Running on your server
│  - Port: 9000                           │  ← Self-hosted
│  - Credentials: minioadmin              │  ← Your credentials
└─────────────────────────────────────────┘
              ↓
        NO AWS INVOLVED ✅
```

## What You're Using

| Component | What It Is | Cost |
|-----------|-----------|------|
| MinIO | Self-hosted S3-compatible storage | **FREE** |
| AWS SDK | Open-source Java library | **FREE** |
| S3Presigner | Local signing algorithm | **FREE** |
| AWS Signature V4 | Cryptographic algorithm | **FREE** |

## What Would Cost Money

You'd only pay AWS if you:
1. ❌ Used real AWS S3 (cloud storage)
2. ❌ Set endpoint to `s3.amazonaws.com`
3. ❌ Used AWS IAM credentials
4. ❌ Stored data on AWS servers

**You're doing NONE of these!** ✅

## Your Configuration

```properties
# This points to YOUR MinIO, NOT AWS
media.s3.endpoint=http://minio:9000  # ← Your local server
media.s3.access-key=minioadmin        # ← Your MinIO key
media.s3.secret-key=minioadmin        # ← Your MinIO secret
```

## How Signing Works (100% Local)

1. Your media-service receives a request for a reel
2. It reads the MinIO URL from the database
3. It generates a signature **locally** using cryptography
4. It appends the signature to the URL
5. It returns the signed URL to the client

**No network calls to AWS. No AWS account needed. No charges.**

## The Name Confusion

"AWS SDK" sounds like it requires AWS, but it's just:
- A **protocol** (S3 API) that many services use
- A **library** that works with any S3-compatible storage
- An **open standard** (like HTTP or REST)

Think of it like:
- Using Chrome's HTML renderer doesn't require Google's servers
- Using PostgreSQL JDBC driver doesn't require PostgreSQL Inc.'s servers
- Using AWS SDK doesn't require AWS servers (if you point it to MinIO)

## Verification

Check your configuration:
```bash
# Your endpoint
echo $MEDIA_S3_ENDPOINT
# Output: http://minio:9000  ← NOT s3.amazonaws.com

# Your service
curl http://localhost:9000/minio/health/live
# Output: 200 OK  ← Your local MinIO
```

## MinIO: The Open Source Alternative

MinIO is:
- ✅ Open source (Apache License 2.0)
- ✅ 100% free for any use
- ✅ S3-compatible (same API as AWS)
- ✅ Self-hosted (runs on your infrastructure)
- ✅ No cloud provider needed
- ✅ No usage charges ever

## Bottom Line

**Total AWS Cost: $0** 🎉

You're using:
- Your own servers
- Your own storage
- Your own credentials
- Open-source software

The "AWS" in the library name is just because Amazon created the S3 protocol that became an industry standard. Many companies (MinIO, Wasabi, Backblaze, etc.) implement the same protocol.

## Summary

```
AWS SDK = Tool (free) ✅
MinIO = Storage (free, self-hosted) ✅
Signing = Local algorithm (free) ✅
AWS Services = Not used at all ✅

Total AWS Bill = $0.00 🎉
```

You're good to go! No AWS charges, now or ever (unless you choose to migrate to AWS S3 in the future).

