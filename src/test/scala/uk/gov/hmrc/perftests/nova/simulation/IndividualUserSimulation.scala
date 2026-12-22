/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.nova.simulation

import uk.gov.hmrc.performance.simulation.PerformanceTestRunner
import uk.gov.hmrc.perftests.nova.requests.InitialQuestionsRequests._
import uk.gov.hmrc.perftests.nova.requests.StartNotificationRequests._
import uk.gov.hmrc.perftests.nova.requests.AuthLoginRequests._
import uk.gov.hmrc.perftests.nova.requests.NotificationTaskListRequests._
import uk.gov.hmrc.perftests.nova.requests.AddYourDetailsRequests._
import uk.gov.hmrc.perftests.nova.requests.AddYourAddressRequests._
import uk.gov.hmrc.perftests.nova.requests.AddressLookupRequests._
import uk.gov.hmrc.perftests.nova.requests.AddPurchaserDetailsRequests._
import uk.gov.hmrc.perftests.nova.requests.AddPurchaserAddressRequests._

trait IndividualUserSimulation extends PerformanceTestRunner {

  setup(
    "individual-importing-from-outside-eu-journey",
    "Private individual notifying vehicle import from outside EU"
  ) withRequests (
    navigateToAuth,
    authLogInAsIndividual,
    navigateToNovaEntryPoint,
    navigateToLandingPage,
    navigateToBeforeYouContinuePage,
    navigateFromBeforeYouContinuePage,
    navigateToVehicleFromEU,
    selectVehicleFromEUNo,
    navigateToVehicleOutsideEU
  )

  private def setupNotificationOnBehalfOfPurchaser(
    journeyName: String,
    journeyDescription: String,
    isBusinessNotifier: Boolean,
    isBusinessPurchaser: Boolean
  ): Unit = {

    val (selectNotifierType, navigateToNotifierName, submitNotifierName) =
      if (isBusinessNotifier)
        (selectBusiness, navigateToAddYourBusinessName, submitAddYourBusinessName)
      else
        (selectPrivateIndividual, navigateToAddYourName, submitAddYourName)

    val (selectPurchaserType, navigateToPurchaserDetails, submitPurchaserDetails) =
      if (isBusinessPurchaser)
        (selectPurchaserIsBusiness, navigateToPurchaserBusinessName, submitPurchaserBusinessName)
      else
        (selectPurchaserIsPrivateIndividual, navigateToPurchaserName, submitPurchaserName)

    setup(
      journeyName,
      journeyDescription
    ) withRequests (
      // Auth
      navigateToAuth,
      authLogInAsIndividual,

      // Start Notification
      navigateToNovaEntryPoint,
      navigateToLandingPage,
      navigateToBeforeYouContinuePage,
      navigateFromBeforeYouContinuePage,

      // Initial Questions
      navigateToVehicleFromEU,
      selectVehicleFromEUYes,
      navigateToAreYouABusinessOrPrivateIndividual,
      selectNotifierType,
      navigateToNotifyingAsPurchaserOrOnBehalf,
      selectNotifyingOnBehalf,
      navigateToIsThePurchaserABusinessOrPrivateIndividual,
      selectPurchaserType,

      // Check your answers - Initial Questions
      navigateToCheckYourAnswersInitialQuestions,
      submitCheckYourAnswersInitialQuestions,
      navigateToCreateVehicleNotification,

      // Add your details
      navigateToNotifierName,
      submitNotifierName,
      navigateToAddContactNumbers,
      submitAddContactNumbers,
      navigateToAddEmailAddress,
      submitAddEmailAddress,

      // Check your answers - Add your details
      navigateToCheckYourAnswersAddYourDetails,
      submitCheckYourAnswersAddYourDetails,
      navigateToCreateVehicleNotification,

      // Add your address
      navigateToIsYourAddressInTheUK,
      selectIsYourAddressInTheUK(answer = true),
      navigateToBeginAddressLookup(isUK = true),
      navigateToFindYourAddress,
      submitFindYourAddress,
      navigateToAddressSelection,
      navigateToReviewAndConfirmAddress(isUK = true),
      submitYourAddress(isUK = true),
      navigateToAddressLookupCallback,
      navigateToCreateVehicleNotification,

      // Add purchaser details
      navigateToPurchaserDetails,
      submitPurchaserDetails,
      navigateToCheckYourAnswersPurchaserDetails,
      submitCheckYourAnswersPurchaserDetails,
      navigateToCreateVehicleNotification,

      // Add purchaser address
      navigateToIsPurchaserAddressInTheUK,
      selectIsPurchaserAddressInTheUK(answer = true),
      navigateToBeginAddressLookup(isUK = true),
      navigateToFindPurchaserAddress,
      submitFindYourAddress,
      navigateToAddressSelection,
      navigateToReviewAndConfirmPurchaserAddress(isUK = true),
      submitPurchaserAddress(isUK = true),
      navigateToPurchaserAddressLookupCallback,
      navigateToCreateVehicleNotification
    )
  }

  setupNotificationOnBehalfOfPurchaser(
    journeyName = "individual-notifying-on-behalf-of-business",
    journeyDescription = "Private individual as business notifying on behalf of a business purchaser",
    isBusinessNotifier = true,
    isBusinessPurchaser = true
  )

  setupNotificationOnBehalfOfPurchaser(
    journeyName = "private-individual-notifying-on-behalf-of-business",
    journeyDescription = "Private individual acting on behalf of a business purchaser",
    isBusinessNotifier = false,
    isBusinessPurchaser = true
  )
}
