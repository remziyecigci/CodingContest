# cb_tracker.py

import argparse
import os
import sys
import json # For storing richer data
import datetime

# Changed config file name and its purpose
CONFIG_FILE_NAME = ".cb_tracker_data.json"

def get_config_path():
    """Gets the absolute path to the config file in the current directory."""
    return os.path.join(os.getcwd(), CONFIG_FILE_NAME)

def load_tracked_data():
    """Loads the tracked file data (path: {mtime, size}) from the JSON config file."""
    config_path = get_config_path()
    if not os.path.exists(config_path):
        return {} # Return an empty dictionary if no data file
    try:
        with open(config_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
        return data
    except json.JSONDecodeError:
        print(f"Warning: Tracking data file {config_path} is corrupted. Initializing fresh.")
        return {}
    except Exception as e:
        print(f"Error loading tracking data from {config_path}: {e}")
        return {}

def save_tracked_data(tracked_data_dict):
    """Saves the tracked file data to the JSON config file."""
    config_path = get_config_path()
    try:
        with open(config_path, 'w', encoding='utf-8') as f:
            json.dump(tracked_data_dict, f, indent=2, sort_keys=True) # indent for readability
    except Exception as e:
        print(f"Error saving tracking data to {config_path}: {e}")

def get_file_metadata(file_path):
    """Gets mtime and size of a file."""
    try:
        stat_info = os.stat(file_path)
        return {"mtime": stat_info.st_mtime, "size": stat_info.st_size}
    except FileNotFoundError:
        return None
    except Exception as e:
        print(f"Error getting metadata for {file_path}: {e}")
        return None

def handle_init(args):
    """Initializes tracking in the current directory."""
    config_path = get_config_path()
    if os.path.exists(config_path):
        # Check if it's an old format file
        try:
            with open(config_path, 'r', encoding='utf-8') as f:
                first_char = f.read(1)
                if first_char != '{' and first_char != '': # Simple check for non-JSON
                    print(f"Warning: Existing tracking file {config_path} appears to be in an old format.")
                    print("Consider backing it up and re-initializing for the new version with status tracking.")
                    return
            print(f"Tracking already initialized in this directory ({config_path}).")
        except Exception: # If reading fails, it might be an empty or problematic file
             print(f"Tracking already initialized, but file {config_path} might be empty/corrupted.")
    else:
        save_tracked_data({}) # Create an empty JSON file
        print(f"Initialized empty tracking data file: {config_path}")
        print("You can now use 'add' to start tracking files or folders.")

def handle_add(args):
    """Adds files or contents of folders to tracking, recording their initial state."""
    if not os.path.exists(get_config_path()):
        print(f"Tracking not initialized. Run '{os.path.basename(sys.argv[0])} init' first.")
        return

    tracked_data = load_tracked_data()
    added_count = 0
    
    files_to_process_args = list(args.filepaths)
    processed_abs_paths_this_run = set()

    while files_to_process_args:
        path_arg = files_to_process_args.pop(0)
        abs_path = os.path.abspath(path_arg)

        if abs_path in processed_abs_paths_this_run:
            continue
        processed_abs_paths_this_run.add(abs_path)
        
        relative_path = os.path.relpath(abs_path, os.getcwd())

        if not os.path.exists(abs_path):
            print(f"Warning: Path '{path_arg}' (resolved to '{relative_path}') does not exist.")
            continue
        
        if relative_path == os.path.basename(get_config_path()):
            print(f"Skipping the tracking data file itself: {relative_path}")
            continue

        def add_single_file(file_rel_path, file_abs_path):
            nonlocal added_count
            if file_rel_path in tracked_data:
                print(f"File '{file_rel_path}' is already tracked. Use 'update' to refresh its state if needed.")
                return False # Not newly added
            
            metadata = get_file_metadata(file_abs_path)
            if metadata:
                tracked_data[file_rel_path] = metadata
                print(f"Added '{file_rel_path}' to tracking.")
                added_count += 1
                return True
            else:
                print(f"Could not get metadata for '{file_rel_path}'. Not added.")
                return False

        if os.path.isfile(abs_path):
            add_single_file(relative_path, abs_path)
        elif os.path.isdir(abs_path):
            print(f"Processing folder '{relative_path}'...")
            for dirpath, _, filenames in os.walk(abs_path):
                for filename in filenames:
                    file_full_abs_path = os.path.join(dirpath, filename)
                    file_relative_path = os.path.relpath(file_full_abs_path, os.getcwd())
                    
                    if file_relative_path == os.path.basename(get_config_path()):
                        print(f"  Skipping the tracking data file itself: {file_relative_path}")
                        continue
                    add_single_file(file_relative_path, file_full_abs_path)
        else:
            print(f"Warning: '{path_arg}' (resolved to '{relative_path}') is not a file or directory.")
            
    if added_count > 0:
        save_tracked_data(tracked_data)
        print(f"\nAdded {added_count} new file(s) to tracking.")
    else:
        print("\nNo new files were added to tracking.")


def handle_remove(args):
    """Removes files or all tracked files within a folder from tracking."""
    if not os.path.exists(get_config_path()):
        print("Tracking not initialized or tracking data file missing.")
        return

    tracked_data = load_tracked_data()
    if not tracked_data:
        print("No files are currently tracked. Nothing to remove.")
        return

    overall_removed_count = 0

    for path_arg_raw in args.filepaths:
        path_arg_abs = os.path.abspath(path_arg_raw)
        path_arg_rel_normalized = os.path.normpath(os.path.relpath(path_arg_abs, os.getcwd()))
        
        removed_this_arg = False
        if path_arg_rel_normalized in tracked_data:
            del tracked_data[path_arg_rel_normalized]
            print(f"Removed tracked file: '{path_arg_rel_normalized}'")
            overall_removed_count += 1
            removed_this_arg = True
            continue # Prioritize direct file match

        if os.path.isdir(path_arg_abs):
            folder_to_scan_rel = path_arg_rel_normalized
            files_to_remove_from_folder = set()
            prefix_to_match = folder_to_scan_rel + os.sep if folder_to_scan_rel != '.' else ''
            
            for tracked_file_path in tracked_data.keys():
                if folder_to_scan_rel == '.' or tracked_file_path.startswith(prefix_to_match):
                    files_to_remove_from_folder.add(tracked_file_path)
            
            if files_to_remove_from_folder:
                print(f"Found {len(files_to_remove_from_folder)} tracked files under '{path_arg_raw}':")
                # ... (confirmation logic as before)
                try:
                    confirm = input(f"Remove these {len(files_to_remove_from_folder)} files from tracking? (y/N): ")
                except EOFError: confirm = 'n'; print("Non-interactive, defaulting to 'No'.")

                if confirm.lower() == 'y':
                    count_this_folder = 0
                    for f_rem in files_to_remove_from_folder:
                        if f_rem in tracked_data:
                            del tracked_data[f_rem]
                            overall_removed_count += 1 # Ensure overall_removed_count is accurate
                            count_this_folder +=1
                            removed_this_arg = True
                    print(f"Removed {count_this_folder} files from tracking under folder '{folder_to_scan_rel}'.")
                else:
                    print(f"Removal from folder '{folder_to_scan_rel}' cancelled.")
            elif not removed_this_arg: # only if not already removed as a direct file
                 print(f"No tracked files found within folder '{folder_to_scan_rel}'.")
        
        elif not removed_this_arg:
            print(f"Path '{path_arg_raw}' ('{path_arg_rel_normalized}') is not a tracked file nor a directory with tracked files.")

    if overall_removed_count > 0:
        save_tracked_data(tracked_data)
        print(f"\nTotal unique files removed from tracking: {overall_removed_count}")
    elif not any(removed_this_arg for _ in args.filepaths): # Crude check if any operation resulted in removal attempt
        print("\nNo files were removed from tracking in this operation.")


def handle_list(args):
    """Lists all currently tracked files."""
    if not os.path.exists(get_config_path()):
        print("Tracking not initialized or data file missing.")
        return

    tracked_data = load_tracked_data()
    if not tracked_data:
        print("No files are currently tracked.")
    else:
        print("Tracked files:")
        for file_path in sorted(tracked_data.keys()):
            # We don't show status here, just list. Status command will do that.
            exists_marker = " (exists)" if os.path.exists(file_path) else " (MISSING!)"
            print(f"  - {file_path}{exists_marker}")

def handle_status(args):
    """Shows the status of tracked files (modified, deleted)."""
    if not os.path.exists(get_config_path()):
        print("Tracking not initialized or data file missing.")
        return

    tracked_data = load_tracked_data()
    if not tracked_data:
        print("No files are currently tracked. Nothing to status.")
        return

    print("Status of tracked files:")
    modified_files = []
    deleted_files = []
    up_to_date_count = 0

    for file_path, stored_metadata in tracked_data.items():
        current_metadata = get_file_metadata(file_path)

        if current_metadata is None: # File not found
            deleted_files.append(file_path)
        else:
            # Timestamps can have float precision issues. Compare int part or with tolerance.
            # For simplicity, direct compare. Size is more robust.
            if (current_metadata["mtime"] != stored_metadata["mtime"] or
                current_metadata["size"] != stored_metadata["size"]):
                modified_files.append(file_path)
            else:
                up_to_date_count += 1
    
    if not modified_files and not deleted_files:
        print("All tracked files are up-to-date.")
        return

    if modified_files:
        print("\n  Modified files (need 'update'):")
        for f in sorted(modified_files):
            print(f"    M {f}")
    
    if deleted_files:
        print("\n  Deleted files (need 'remove' or 'update' if restored):")
        for f in sorted(deleted_files):
            print(f"    D {f}")
            
    if up_to_date_count > 0 and (modified_files or deleted_files):
        print(f"\n  {up_to_date_count} file(s) are up-to-date.")
    
    print("\nUse 'update <file/folder>' to update tracked state to current version.")
    print("Use 'remove <file/folder>' to untrack files.")


def handle_update(args):
    """Updates the stored state (mtime, size) of tracked files to their current state."""
    if not os.path.exists(get_config_path()):
        print("Tracking not initialized or data file missing.")
        return

    tracked_data = load_tracked_data()
    if not tracked_data:
        print("No files are currently tracked. Nothing to update.")
        return

    updated_count = 0
    paths_to_update = set()

    if not args.filepaths or '.' in args.filepaths : # Update all if no specific paths or '.' is given
        print("Updating all tracked files...")
        paths_to_update.update(tracked_data.keys())
    else:
        for path_arg_raw in args.filepaths:
            path_arg_abs = os.path.abspath(path_arg_raw)
            path_arg_rel_normalized = os.path.normpath(os.path.relpath(path_arg_abs, os.getcwd()))

            if path_arg_rel_normalized in tracked_data:
                paths_to_update.add(path_arg_rel_normalized)
            elif os.path.isdir(path_arg_abs):
                print(f"Checking for tracked files within folder '{path_arg_rel_normalized}' to update...")
                prefix_to_match = path_arg_rel_normalized + os.sep if path_arg_rel_normalized != '.' else ''
                found_in_folder = False
                for tracked_file in tracked_data.keys():
                    if tracked_file.startswith(prefix_to_match):
                        paths_to_update.add(tracked_file)
                        found_in_folder = True
                if not found_in_folder:
                     print(f"  No tracked files found within '{path_arg_rel_normalized}'.")
            else:
                print(f"Warning: '{path_arg_raw}' is not a tracked file or a directory containing tracked files. Cannot update.")

    if not paths_to_update:
        print("No files selected or found for update.")
        return

    for file_path in sorted(list(paths_to_update)):
        if file_path not in tracked_data: 
            # This might happen if a folder was specified but some files within it were not actually tracked.
            # Or if a file was removed between finding it and processing it (less likely here).
            print(f"Skipping '{file_path}' as it's not currently in the tracking data (possibly removed or never added).")
            continue

        current_metadata = get_file_metadata(file_path)
        if current_metadata:
            if (current_metadata["mtime"] != tracked_data[file_path]["mtime"] or
                current_metadata["size"] != tracked_data[file_path]["size"]):
                tracked_data[file_path] = current_metadata
                print(f"Updated state for '{file_path}'.")
                updated_count += 1
            else:
                print(f"'{file_path}' is already up-to-date. No changes to metadata.")
        else:
            print(f"Warning: Could not find or get metadata for '{file_path}'. State not updated. It might have been deleted.")

    if updated_count > 0:
        save_tracked_data(tracked_data)
        print(f"\nSuccessfully updated the state for {updated_count} file(s).")
    else:
        print("\nNo file states needed updating based on the provided paths.")


def handle_extract(args): # Mostly same, just reads from new data structure
    """Extracts content of all tracked files into a single output file."""
    if not os.path.exists(get_config_path()):
        print("Tracking not initialized or data file missing.")
        return

    tracked_data = load_tracked_data()
    if not tracked_data:
        print("No files are tracked. Nothing to extract.")
        return
    
    tracked_files_list = sorted(list(tracked_data.keys())) # Get list of paths

    output_file = args.output
    abs_output_file = os.path.abspath(output_file)
    relative_output_path = os.path.relpath(abs_output_file, os.getcwd())

    if relative_output_path == os.path.basename(get_config_path()):
        print(f"Error: The output file '{output_file}' cannot be the tracking data file itself.")
        return

    if relative_output_path in tracked_data: # Check if output is a tracked file
        try:
            confirm = input(f"Warning: The output file '{output_file}' is itself a tracked file. "
                            "Proceeding will overwrite its tracked content. Continue? (y/N): ")
            if confirm.lower() != 'y':
                print("Extraction cancelled.")
                return
        except EOFError:
             print("Warning: Output file is tracked. Non-interactive mode, proceeding with overwrite.")
            
    extracted_count = 0
    skipped_binary = 0
    missing_count = 0

    try:
        with open(output_file, 'w', encoding='utf-8', errors='replace') as outfile:
            outfile.write(f"# Codebase Tracker Extraction: All tracked files concatenated\n")
            outfile.write(f"# Output generated on: {datetime.datetime.now()}\n")
            outfile.write(f"# Total files to process: {len(tracked_files_list)}\n\n")

            for file_path in tracked_files_list:
                if not os.path.exists(file_path):
                    print(f"Warning: Tracked file '{file_path}' not found. Skipping.")
                    outfile.write(f"\n--- !!! FILE NOT FOUND: {file_path} !!! ---\n\n")
                    missing_count +=1
                    continue
                
                if os.path.abspath(file_path) == abs_output_file:
                    print(f"Info: Skipping reading from '{file_path}' as it is the current output file.")
                    outfile.write(f"\n--- !!! SKIPPED READING OUTPUT FILE (ITSELF): {file_path} !!! ---\n\n")
                    continue

                outfile.write(f"\n--- START OF FILE: {file_path} ---\n")
                try:
                    with open(file_path, 'r', encoding='utf-8', errors='surrogateescape') as infile:
                        content = infile.read()
                        outfile.write(content)
                    extracted_count +=1
                except UnicodeDecodeError:
                    outfile.write(f"--- !!! SKIPPED (partial) BINARY CONTENT or UNEXPECTED ENCODING: {file_path} !!! ---")
                    print(f"Warning: File '{file_path}' has an incompatible encoding. Content may be partial or replaced.")
                    skipped_binary +=1
                except Exception as e:
                    outfile.write(f"--- !!! ERROR READING FILE: {file_path} ({e}) !!! ---")
                    print(f"Error reading file '{file_path}': {e}")
                outfile.write(f"\n--- END OF FILE: {file_path} ---\n\n")
        
        print(f"\nExtraction complete. Output written to: {output_file}")
        if extracted_count > 0: print(f"Successfully extracted content from {extracted_count} file(s).")
        if missing_count > 0: print(f"Could not find {missing_count} tracked file(s).")
        if skipped_binary > 0: print(f"Skipped or partially read content of {skipped_binary} file(s) due to encoding issues.")

    except Exception as e:
        print(f"Error during extraction: {e}")

def main():
    parser = argparse.ArgumentParser(
        description="A simple script to track specific files/folders, their status, and extract content.",
        formatter_class=argparse.RawTextHelpFormatter,
        epilog=f"""Examples:
  {sys.argv[0]} init
  {sys.argv[0]} add main.py src/ data.csv
  {sys.argv[0]} status
  {sys.argv[0]} update main.py       # Update status of main.py
  {sys.argv[0]} update .             # Update status of ALL tracked files
  {sys.argv[0]} remove src/utils.py
  {sys.argv[0]} remove src/          # Untrack all files from src/ folder
  {sys.argv[0]} list
  {sys.argv[0]} extract codebase.txt"""
    )
    subparsers = parser.add_subparsers(title="commands", dest="command", required=True)

    parser_init = subparsers.add_parser("init", help="Initialize tracking in the current directory.")
    parser_init.set_defaults(func=handle_init)

    parser_add = subparsers.add_parser("add", help="Add file(s) or folder(s) to tracking and record their state.")
    parser_add.add_argument("filepaths", nargs="+", help="Path(s) to the file(s) or folder(s) to track.")
    parser_add.set_defaults(func=handle_add)

    parser_remove = subparsers.add_parser("remove", help="Remove file(s) or all files within a folder from tracking.")
    parser_remove.add_argument("filepaths", nargs="+", help="Path(s) to untrack.")
    parser_remove.set_defaults(func=handle_remove)

    parser_list = subparsers.add_parser("list", help="List all tracked files.")
    parser_list.set_defaults(func=handle_list)

    parser_status = subparsers.add_parser("status", help="Show status of tracked files (modified, deleted).")
    parser_status.set_defaults(func=handle_status)

    parser_update = subparsers.add_parser("update", help="Update the recorded state of tracked files to their current version.")
    parser_update.add_argument("filepaths", nargs="*", help="File(s) or folder(s) to update. If none, updates all tracked files (or use '.').")
    parser_update.set_defaults(func=handle_update)
    
    parser_extract = subparsers.add_parser("extract", help="Extract content of all tracked files into one .txt file.")
    parser_extract.add_argument("output", help="Name of the output .txt file.")
    parser_extract.set_defaults(func=handle_extract)

    args = parser.parse_args()
    args.func(args)

if __name__ == "__main__":
    main()