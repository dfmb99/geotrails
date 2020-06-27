import React, {FC, useEffect, useState} from 'react';
import './Reports.css'
import {RouteComponentProps} from "react-router";
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {connect} from "react-redux";
import {Paper, Table, TableBody, TableCell, TableHead, TableRow} from "@material-ui/core";
import {Report} from "../../http/httpTypes";
import {getReports} from "../../http/http";

interface IProps extends RouteComponentProps<any>, StateProps {

}

const Reports : FC<IProps> = (props) => {

    const [rows, setRows] = useState<Report[]>([])
    const [page, setPage] = useState<number>(0)
    const [nElements, setNElements] = useState<number>(10)
    const [total, setTotal] = useState<number>(0)

    useEffect(() => {
        if(props.token !== '')
            getReports(props.token, page, nElements, props.idiom.idiom).then(
                response => {
                    setRows(response.data.content)
                    setTotal(response.data.total)
                }
            )
    }, [page, props.token, nElements])

    return (
        <div className='reports-wrapper'>
            <p className='reports-intro-wrapper'>{props.idiom.reports.intro}</p>
            <Paper>
                <Table stickyHeader>
                    <TableHead>
                        <TableRow className='reports-head-wrapper'>
                            <TableCell>{props.idiom.reports.owner}</TableCell>
                            <TableCell>{props.idiom.reports.status}</TableCell>
                            <TableCell>{props.idiom.reports.type}</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>

                    </TableBody>
                </Table>
            </Paper>
        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(Reports);
  