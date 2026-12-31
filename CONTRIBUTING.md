# Contributing

Thank you for helping. Small pull requests are the easiest to review.

1. Fork this repository and clone your fork.
2. Create a branch: `git checkout -b my-change`
3. Make your change. For a new test, follow "Write your first test" in the [README](README.md).
4. Start an emulator and run `.\mvnw.cmd verify` on Windows, or `./mvnw verify` on macOS and Linux. It must end with `BUILD SUCCESS`.
5. Commit with a short message that says what you did, for example `test: swipe a product out of the cart`.
6. Push your branch and open a pull request to `master`.

Before you write code, read the [code guide](docs/CODE-GUIDE.md). A new test must serve a risk from the [test strategy](docs/TEST-STRATEGY.md). If you add a test or a known issue, change the numbers there and in the README too.

Test only the [Sauce Labs sample app](https://github.com/saucelabs/sample-app-mobile) in `apps/`, which is made for practice.
