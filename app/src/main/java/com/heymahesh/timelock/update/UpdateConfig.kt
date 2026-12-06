package com.heymahesh.timelock.update

object UpdateConfig {
    const val OWNER = "mahesh2-lab"
    const val REPO = "TimeLock"
    const val GITHUB_API_LATEST_RELEASE_URL = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    const val GITHUB_RELEASES_URL = "https://github.com/$OWNER/$REPO/releases/latest/download/update.json"
}
