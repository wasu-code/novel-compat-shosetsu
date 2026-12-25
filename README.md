> [!WARNING]
>  This repository provides a very basic implementation and may not be production-ready. For a more advanced implementation, please refer to the [Keiyoushi](https://github.com/keiyoushi/extensions-source) repository.

## First steps
When setting up your implementation, make sure to start by updating [`project.properties`](./project.properties)

If you want the GitHub workflow to build APKs, add the following [repository secrets](https://docs.github.com/en/actions/how-tos/write-workflows/choose-what-workflows-do/use-secrets#creating-secrets-for-a-repository):
+ `SIGNING_KEY` - Base64-encoded contents of the entire `.jks` keystore file.
+ `ALIAS` - Alias/name of the key inside the `.jks` keystore.
+ `KEY_STORE_PASSWORD` - Password used to open the `.jks` keystore.
+ `KEY_PASSWORD` - Password for the specific signing key identified by `ALIAS`.

## Considerations

If you are creating a non-manga repository, ensure that the following files are properly adapted to your project's purpose:
+ [`gradle/libs.versions.toml`](./gradle/libs.versions.toml) - Dependencies required by your project, especially the extension library (e.g. Tachiyomix) being used.
+ [`core/AndroidManifest.xml`](./core/AndroidManifest.xml) - Metadata expected by the host application.
+ [`gradle/build-logic/src/main/kotlin/Constants.kt`](./gradle/build-logic/src/main/kotlin/Constants.kt) - The target `EXTENSION_LIB` version.
+ [`gradle/proguard-rules.pro`](./gradle/proguard-rules.pro) - R8 rules. Release builds keep extension code unchanged while allowing utility code to be shrunk and obfuscated. Update this file when adding or renaming utility packages.

<details>
  <summary>
    
## Using the template in your project

  </summary>
  

## Using template

Let's say you have repo `foo`. In `foo`:

```
git remote add template https://github.com/wasu-code/tachi-extensions-template.git
git remote set-branches template main
git fetch template
```

You should now have two remotes (you can check with `git remote`):

```
origin    # Your actual project repository
template  # The template repository
```

Make sure you're on the branch you want to update (e.g. `main`) and merge the template into your repository:

```
git checkout main
git merge template/main --allow-unrelated-histories
```

The `--allow-unrelated-histories` flag is important if the repositories were created independently and don't share Git history.

Resolve any merge conflicts, then:

```
git push origin main
```

## Staying up to date

Whenever template repository gets updated, you can get those changes in your project with:

```
git fetch template
git merge template/main
git push origin main
```

</details>
