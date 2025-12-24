#!/usr/bin/env python3
"""
Postman Collection V1 API Updater
Updates all API endpoints in the Postman collection to use /api/v1 format
"""

import json
import sys
from pathlib import Path

def fix_path_array(path_array):
    """Fix a path array to include v1 if missing"""
    if not isinstance(path_array, list) or len(path_array) < 2:
        return path_array, False

    # Check if path starts with "api" and next element is not "v1"
    if path_array[0] == "api" and path_array[1] != "v1":
        # Insert v1 after api
        new_path = [path_array[0], "v1"] + path_array[1:]
        return new_path, True

    return path_array, False

def process_url_object(url_obj):
    """Process a URL object and fix its path if needed"""
    fixed = False

    if isinstance(url_obj, dict) and 'path' in url_obj:
        new_path, was_fixed = fix_path_array(url_obj['path'])
        if was_fixed:
            url_obj['path'] = new_path
            fixed = True

    return fixed

def traverse_and_fix(obj, path_prefix=""):
    """Recursively traverse and fix all URL objects"""
    fixes = []

    if isinstance(obj, dict):
        # Check if this is a URL object
        if 'url' in obj and isinstance(obj['url'], dict):
            if process_url_object(obj['url']):
                name = obj.get('name', 'Unknown')
                fixes.append(f"{path_prefix} -> {name}")

        # Recurse into all dict values
        for key, value in obj.items():
            new_prefix = f"{path_prefix}.{key}" if path_prefix else key
            fixes.extend(traverse_and_fix(value, new_prefix))

    elif isinstance(obj, list):
        for idx, item in enumerate(obj):
            new_prefix = f"{path_prefix}[{idx}]"
            fixes.extend(traverse_and_fix(item, new_prefix))

    return fixes

def main():
    collection_file = Path("API Gateway.postman_collection.json")

    if not collection_file.exists():
        print(f"❌ File not found: {collection_file}")
        sys.exit(1)

    print(f"📖 Reading {collection_file}...")

    try:
        with open(collection_file, 'r', encoding='utf-8') as f:
            data = json.load(f)
    except json.JSONDecodeError as e:
        print(f"❌ JSON parsing error: {e}")
        sys.exit(1)

    collection_name = data.get('info', {}).get('name', 'Unknown')
    print(f"✅ Loaded collection: {collection_name}")

    # Find and fix all URLs
    print("\n🔍 Scanning for URLs without v1...")
    fixes = traverse_and_fix(data)

    if fixes:
        print(f"\n✅ Fixed {len(fixes)} endpoint(s):\n")
        for fix in fixes:
            print(f"   • {fix}")

        # Save the updated collection
        print(f"\n💾 Saving updated collection...")
        with open(collection_file, 'w', encoding='utf-8') as f:
            json.dump(data, f, indent=2, ensure_ascii=False)

        print(f"✅ Collection updated successfully!")
    else:
        print(f"✅ All endpoints already use /api/v1 format - no changes needed")

    # Summary
    print(f"\n📊 Summary:")
    print(f"   Collection: {collection_name}")
    print(f"   Top-level folders: {len(data.get('item', []))}")
    print(f"   URLs updated: {len(fixes)}")

if __name__ == "__main__":
    main()

