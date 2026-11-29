import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "Should return all students"

    request {
        method GET()
        url "/students"

        headers {
            header("Authorization", "Bearer contract-token")
        }
    }

    response {
        status OK()

        headers {
            contentType(applicationJson())
        }

        body([
            [
                id: 1,
                rollNumber: "2400040264",
                firstName: "Ganesh",
                lastName: "Yarrabadi",
                email: "ganesh@example.com",
                phone: "9876543210",
                department: "CSE",
                year: 2,
                section: "A"
            ]
        ])
    }
}