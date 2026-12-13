<!-- [![Build and Analyze](https://github.com/phoenixctms/ctsms/actions/workflows/build.yml/badge.svg)](https://github.com/phoenixctms/ctsms/actions/workflows/build.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=phoenixctms_ctsms&metric=alert_status)](https://sonarcloud.io/dashboard?id=phoenixctms_ctsms) -->
[![Build and Test](https://github.com/phoenixctms/ctsms/actions/workflows/test.yml/badge.svg)](https://github.com/phoenixctms/ctsms/actions/workflows/test.yml)
<a href="https://codespaces.new/phoenixctms/ctsms"><img src="https://github.com/codespaces/badge.svg" height="20" alt="Open in GitHub Codespaces"></a>

Phoenix CTMS
=====

Phoenix CTMS is a large web application combining capabilities of database software used in clinical research in one modular system.

* __PRS__ (Patient Recruitment System)
* __CTMS__ (Clinical Trial Management System)
* __CDMS__ (Clinical Data Management System)

This unmatched feature set is geared to support all operational and regulatory requirements of the clinical front end in academic research, at CROs (Contract Research Organisations) and hospitals conducting clinical studies of any phase.

![alt text](https://www.phoenixctms.org/wp-content/uploads/2019/03/modules_en.png)

After years of collaborative development with trial sites at the Medical University of Graz, the Phoenix CTMS now becomes publicly available (LGPL 2.1). It could be the perfect choice if you e.g.

* need a private, _encrypted_ subject database for PII (personally identifyable information), to complement your existing CDMS
* need a solution to comply with upcoming _EU-GDPR_ (General Data Protection Regulation)
* want to operate a secure online _signup portal_ for subject candidates
* want a CDMS that gives you unlimited _Javascript_ form scripting support (server- and browserside)
* need to deal with _large_ eCRFs (electronic case report forms)
* want to try a serious open source alternative for eCRFs
* need to formulate complex _ad-hoc_ database queries to list matching subject candidates using _set operations_
* conduct several trials in parallel and need to organize site staff and resources
* need a software to implement various processes for ICH GCP (good clinical practice) compliance
* want a turn-key system that’s operational out-of-the-box, instead of integrating multiple systems

This GitHub repository contains all tiers of the main JEE web application. Transient artifacts generated using AndroMDA are excluded.

Try it (Docker)
-----
The fastest way to evaluate Phoenix is Docker Compose — no VirtualBox and no on-host Maven build. On Windows, install [WSL2](https://learn.microsoft.com/windows/wsl/install) first; Docker Desktop runs on it. See [`phoenixctms/docker`](https://github.com/phoenixctms/docker).

Linux, macOS, or WSL:

```bash
if ! command -v curl >/dev/null 2>&1; then sudo apt-get update && sudo apt-get install -y curl ca-certificates; fi && curl -fsSL https://raw.githubusercontent.com/phoenixctms/docker/master/install.sh | bash
```

Windows PowerShell:

```powershell
irm https://raw.githubusercontent.com/phoenixctms/docker/master/install.ps1 | iex
```

When init finishes, open http://localhost:8888 and log in with the printed `phoenix` password. Signup is at http://localhost:3000. Set `PHOENIX_SIGNUP=false` to skip it.

Build and Install (Debian)
-----
For a classic single-host appliance (or production-style Debian install):

1. Prepare a vanilla recent _Debian_ stable Linux instance (netinst image from the [current amd64 images](https://cdimage.debian.org/debian-cd/current/amd64/iso-cd/)):
  * 2 vCPUs, 4-8 GB RAM and 10-20 GB disk should be fine for a test environment
  * Select basic packages only (no database or webserver)
  * The procedure was also successfully tested with latest _Ubuntu_
2. Open a terminal and run the installer to automatically download, build and configure your Phoenix CTMS:

   ```bash
   sudo apt-get -y install wget ca-certificates
   wget https://raw.githubusercontent.com/phoenixctms/install-debian/master/install.sh -O ~/install.sh
   chmod 755 ~/install.sh
   sudo ~/install.sh
   ```

   The procedure will require internet connectivity to download from debian, maven, cpan mirrors and github. It will take around 1-2 hours to complete. A ready-made `.ova` bootstrap VM is also described on [phoenixctms.org/installation](https://www.phoenixctms.org/installation/).

3. You can now open a browser and log into the system using the link and credentials printed at last.
4. If desired, populate the system with demo data:

   ```bash
   sudo -u ctsms /ctsms/dbtool.sh --load_demo_data
   ```

Third-party fonts
-----

The PDF exports embed the [Liberation fonts](https://github.com/liberationfonts/liberation-fonts) 2.1.5 (Liberation Sans Regular, Bold and Italic, Liberation Mono Bold), licensed under the SIL Open Font License 1.1: see [`core/src/main/resources/org/phoenixctms/ctsms/pdf/fonts/LICENSE-Liberation-Fonts.txt`](core/src/main/resources/org/phoenixctms/ctsms/pdf/fonts/LICENSE-Liberation-Fonts.txt). They print the standard font names of the PDF settings (Helvetica, Helvetica-Bold, Helvetica-Oblique, Courier-Bold) with the same widths, and cover Latin, Cyrillic and Greek. For Chinese, Japanese or Korean, set the `font_*` settings of a PDF export to the path of a TrueType font file with these glyphs; Arabic and Hindi are not supported in the PDF exports. A character the font has no glyph for is printed as a placeholder and logged as a warning.
