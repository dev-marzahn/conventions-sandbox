plugins { id("conventions.affected-check") version "dev" }

affectedCheck { baseBranch = "flaky-tests-base" }
