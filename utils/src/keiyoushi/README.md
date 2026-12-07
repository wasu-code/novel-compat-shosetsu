# Keiyoushi Utilities

This directory contains a selection of utility and networking source files 
sourced from the [Keiyoushi Extensions Source](https://github.com/keiyoushi/extensions-source/) repository.

The files are selectively imported from the upstream project's `core` module.  
Only commonly used utilities are included by default to avoid introducing unnecessary dependencies.

Keiyoushi code is license under Apache License Version 2.0

## Synchronization

The [`sync.sh`](./sync.sh) script is used to fetch selected files from the upstream repository.

The script downloads the **files listed in its [FILES](./sync.sh#L11) configuration** 
from the upstream `main` branch and overwrites their local copies.

+ Only files explicitly listed in the synchronization script are downloaded.
+ Additional utilities can be included by adding their paths to [FILES](./sync.sh#L11).
+ Upstream changes may introduce new dependencies or require adjustments in this project.
+ Review upstream changes before incorporating them into your project.

It is advised not to make manual changes to the files in this directory. 
If need arises remove the file from here and from sync.sh script and create your own utility.

## Maintenance

Manual modifications to the files in this directory are **discouraged**, as they may be overwritten during synchronization.

If a utility needs to be modified:
+ Remove the file from this directory and from the FILES list in `sync.sh`.
+ Create and maintain a local implementation of the utility instead.

This ensures that synchronized files remain consistent with their upstream versions.