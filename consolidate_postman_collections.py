#!/usr/bin/env python3
"""
Consolidate all Postman collections into one comprehensive collection.
Analyzes all endpoints from all services and creates a unified collection.
"""

import json
import os
import uuid
from datetime import datetime
from pathlib import Path

def find_postman_collections(base_path="."):
    """Find all Postman collection files."""
    collections = []
    for root, dirs, files in os.walk(base_path):
        # Skip node_modules, target, .git
        if any(skip in root for skip in ['node_modules', 'target', '.git', '__pycache__']):
            continue

        for file in files:
            if file.endswith('.postman_collection.json') and not file.endswith('.bak'):
                path = os.path.join(root, file)
                collections.append(path)
    return collections

def load_collection(filepath):
    """Load a Postman collection from file."""
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            data = json.load(f)
            return data
    except Exception as e:
        print(f"Error loading {filepath}: {e}")
        return None

def extract_endpoints_info(collection):
    """Extract endpoint information from collection."""
    info = {
        'name': collection.get('info', {}).get('name', 'Unknown'),
        'description': collection.get('info', {}).get('description', ''),
        'endpoints': []
    }

    def walk_items(items, prefix=''):
        endpoints = []
        for item in items:
            if 'item' in item:  # Folder
                folder_name = item.get('name', 'Unnamed')
                endpoints.extend(walk_items(item['item'], f"{prefix}/{folder_name}"))
            elif 'request' in item:  # Request
                req = item['request']
                method = req.get('method', 'GET')

                # Extract URL
                url_obj = req.get('url', '')
                if isinstance(url_obj, dict):
                    raw_url = url_obj.get('raw', '')
                    path = '/'.join(url_obj.get('path', []))
                else:
                    raw_url = url_obj
                    path = raw_url

                endpoints.append({
                    'name': item.get('name', 'Unnamed'),
                    'method': method,
                    'path': path,
                    'url': raw_url,
                    'folder': prefix
                })
        return endpoints

    if 'item' in collection:
        info['endpoints'] = walk_items(collection['item'])

    return info

def create_unified_collection(collections_data):
    """Create a unified Postman collection from all collections."""

    # Base structure
    unified = {
        "info": {
            "name": "Social Media Platform - Complete API",
            "description": f"Unified API collection for all microservices. Generated on {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}. "
                         f"Includes: Auth Service, User Service, Media Service, Feed Service, Messaging Service, Comment Service, Social Graph Service. "
                         f"All routes go through API Gateway on port 8080.",
            "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
            "_postman_id": str(uuid.uuid4()),
            "_exporter_id": "unified-collection-v1"
        },
        "variable": [
            {"key": "gateway_base", "value": "http://localhost:8080", "type": "string"},
            {"key": "api_base", "value": "{{gateway_base}}/api", "type": "string"},
            {"key": "api_v1", "value": "{{gateway_base}}/api/v1", "type": "string"},
            {"key": "ws_url", "value": "http://localhost:8087", "type": "string"},
            {"key": "token", "value": "", "type": "string"},
            {"key": "userId", "value": "1", "type": "string"},
            {"key": "username", "value": "demotest", "type": "string"},
            {"key": "password", "value": "Demo@test1", "type": "string"},
            {"key": "email", "value": "demo@example.com", "type": "string"},
            {"key": "reelId", "value": "", "type": "string"},
            {"key": "conversationId", "value": "", "type": "string"},
            {"key": "messageId", "value": "", "type": "string"},
            {"key": "commentId", "value": "", "type": "string"},
            {"key": "postId", "value": "", "type": "string"}
        ],
        "item": []
    }

    # Priority order for collections
    priority = [
        'API Gateway',
        'Auth Service',
        'User Service',
        'Media Service',
        'Feed Service',
        'Messaging Service',
        'Comment Service',
        'Social Graph Service'
    ]

    # Group collections by priority
    collection_map = {}
    for coll_data in collections_data:
        if coll_data:
            name = coll_data.get('info', {}).get('name', '')
            collection_map[name] = coll_data

    # Add collections in priority order
    added_names = set()
    for prio_name in priority:
        for name, coll in collection_map.items():
            if prio_name.lower() in name.lower() and name not in added_names:
                if 'item' in coll:
                    unified['item'].extend(coll['item'])
                added_names.add(name)
                print(f"Added: {name}")
                break

    # Add any remaining collections
    for name, coll in collection_map.items():
        if name not in added_names:
            if 'item' in coll:
                unified['item'].extend(coll['item'])
            print(f"Added: {name}")

    return unified

def main():
    print("=" * 80)
    print("Postman Collection Consolidation Tool")
    print("=" * 80)
    print()

    # Find all collections
    print("Searching for Postman collections...")
    collection_files = find_postman_collections()
    print(f"Found {len(collection_files)} collections:\n")

    for i, cf in enumerate(collection_files, 1):
        print(f"  {i}. {cf}")
    print()

    # Load all collections
    print("Loading collections...")
    collections_data = []
    endpoint_summary = []

    for cf in collection_files:
        coll = load_collection(cf)
        if coll:
            collections_data.append(coll)
            info = extract_endpoints_info(coll)
            endpoint_summary.append(info)
            print(f"  ✓ {info['name']}: {len(info['endpoints'])} endpoints")

    print()

    # Display endpoint summary
    print("=" * 80)
    print("ENDPOINT SUMMARY")
    print("=" * 80)
    print()

    total_endpoints = 0
    for info in endpoint_summary:
        print(f"\n{info['name']}")
        print("-" * 40)
        if info['description']:
            print(f"Description: {info['description'][:100]}...")
        print(f"Endpoints: {len(info['endpoints'])}")

        # Group by method
        methods = {}
        for ep in info['endpoints']:
            method = ep['method']
            if method not in methods:
                methods[method] = 0
            methods[method] += 1

        for method, count in sorted(methods.items()):
            print(f"  {method}: {count}")

        total_endpoints += len(info['endpoints'])

    print()
    print("=" * 80)
    print(f"TOTAL ENDPOINTS: {total_endpoints}")
    print("=" * 80)
    print()

    # Create unified collection
    print("Creating unified collection...")
    unified = create_unified_collection(collections_data)

    # Save unified collection
    output_path = "postman/Social-Media-Platform-Complete-API.postman_collection.json"
    os.makedirs(os.path.dirname(output_path), exist_ok=True)

    with open(output_path, 'w', encoding='utf-8') as f:
        json.dump(unified, f, indent=2, ensure_ascii=False)

    print(f"✓ Unified collection saved to: {output_path}")

    # Create environment file
    env_output_path = "postman/Social-Media-Platform.postman_environment.json"
    environment = {
        "id": str(uuid.uuid4()),
        "name": "Social Media Platform - Local",
        "values": [
            {"key": "gateway_base", "value": "http://localhost:8080", "enabled": True},
            {"key": "ws_url", "value": "http://localhost:8087", "enabled": True},
            {"key": "auth_service_url", "value": "http://localhost:8084", "enabled": True},
            {"key": "user_service_url", "value": "http://localhost:8081", "enabled": True},
            {"key": "media_service_url", "value": "http://localhost:8082", "enabled": True},
            {"key": "feed_service_url", "value": "http://localhost:8083", "enabled": True},
            {"key": "messaging_service_url", "value": "http://localhost:8087", "enabled": True},
            {"key": "comment_service_url", "value": "http://localhost:8085", "enabled": True},
            {"key": "token", "value": "", "enabled": True},
            {"key": "userId", "value": "1", "enabled": True},
            {"key": "username", "value": "demotest", "enabled": True},
            {"key": "password", "value": "Demo@test1", "enabled": True},
            {"key": "email", "value": "demo@example.com", "enabled": True}
        ],
        "_postman_variable_scope": "environment",
        "_postman_exported_at": datetime.now().isoformat() + "Z",
        "_postman_exported_using": "Postman/10.0.0"
    }

    with open(env_output_path, 'w', encoding='utf-8') as f:
        json.dump(environment, f, indent=2)

    print(f"✓ Environment file saved to: {env_output_path}")
    print()

    # Generate markdown documentation
    doc_path = "postman/API_DOCUMENTATION.md"
    with open(doc_path, 'w', encoding='utf-8') as f:
        f.write("# Social Media Platform - Complete API Documentation\n\n")
        f.write(f"Generated on: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n\n")
        f.write(f"**Total Endpoints**: {total_endpoints}\n\n")
        f.write("## Services Overview\n\n")

        for info in endpoint_summary:
            f.write(f"### {info['name']}\n\n")
            if info['description']:
                f.write(f"{info['description']}\n\n")
            f.write(f"**Total Endpoints**: {len(info['endpoints'])}\n\n")

            # Group endpoints by folder/method
            f.write("#### Endpoints\n\n")
            for ep in sorted(info['endpoints'], key=lambda x: (x['folder'], x['method'], x['name'])):
                f.write(f"- **{ep['method']}** `{ep['path']}` - {ep['name']}\n")
            f.write("\n")

        f.write("\n## Configuration\n\n")
        f.write("### Environment Variables\n\n")
        f.write("```\n")
        f.write("gateway_base=http://localhost:8080\n")
        f.write("ws_url=http://localhost:8087\n")
        f.write("username=demotest\n")
        f.write("password=Demo@test1\n")
        f.write("email=demo@example.com\n")
        f.write("```\n\n")

        f.write("### WebSocket Note\n\n")
        f.write("WebSocket connections for messaging service connect directly to the service:\n")
        f.write("- **HTTP APIs**: `http://localhost:8080/api/v1/...` (through gateway)\n")
        f.write("- **WebSocket**: `http://localhost:8087/ws/messages` (direct to service)\n\n")

        f.write("See `WEBSOCKET_QUICK_REFERENCE.md` for details.\n")

    print(f"✓ API documentation saved to: {doc_path}")
    print()
    print("=" * 80)
    print("CONSOLIDATION COMPLETE!")
    print("=" * 80)
    print()
    print("Import the following files into Postman:")
    print(f"  1. Collection: {output_path}")
    print(f"  2. Environment: {env_output_path}")
    print()
    print("Documentation: " + doc_path)
    print()

if __name__ == "__main__":
    main()

