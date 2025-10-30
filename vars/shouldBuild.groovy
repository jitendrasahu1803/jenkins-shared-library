// vars/shouldBuild.groovy
// Return true/false whether the matrix axis should run for the current environment.
// This function reads pipeline env variables and returns a boolean.
def call() {
  // 'env' is available in the pipeline binding
  def e = binding.hasVariable('env') ? env : [:]

  try {
    // Basic defensive null handling
    def dist = e.DIST ?: ''
    def arch = e.ARCH ?: ''
    def flavor = e.FLAVOR ?: ''

    def distrosOk = (e.DISTROS ?: '').contains(dist)
    def archsOk   = (e.ARCHS ?: '').contains(arch)
    def flavorsOk = (e.FLAVORS ?: '').contains(flavor)

    def compileFlag = (e.CI_COMPILE ?: 'false') == 'true'
    def containerFlag = (e.CI_CONTAINER ?: 'false') == 'true'
    def isCentos9 = (dist == 'centos9')

    return distrosOk && archsOk && flavorsOk && (compileFlag || (containerFlag && isCentos9))
  } catch (Exception ex) {
    // Be conservative on failure
    echo "shouldBuild() error: ${ex}"
    return false
  }
}

