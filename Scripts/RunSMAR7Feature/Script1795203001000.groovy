import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.model.FailureHandling

// The step definitions live in the `steps` package, so the glue must be set
// explicitly. Running the .feature file directly from Katalon does not set the
// glue and every step is reported as undefined; run this test case instead.
CucumberKW.GLUE = ['steps']
CucumberKW.runFeatureFile('Include/features/SMAR-7_SwitchProfile.feature', FailureHandling.STOP_ON_FAILURE)
