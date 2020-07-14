import React, {FC, useEffect, useState} from 'react';
import {dispatchToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import {Sentiments} from "../../../http/httpTypes";
import {getSentiments} from "../../../http/http";
import './Sentiment.css'
import {Paper, Table, TableBody, TableCell, TableHead, TableRow} from "@material-ui/core";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Sentiment: FC<IProps> = (props) => {

    const [sentiments, setSentiment] = useState<Sentiments | undefined>(undefined)

    useEffect(() => {
        if(props.token !== '') {
            getSentiments(props.token, props.idiom.idiom, props.user, 0, 25).then(
                response => {
                    setSentiment(response.data)
                }
            )}
    }, [props.token])



    return (
        <Paper className='sentiments-wrapper'>
            <Table stickyHeader>
                <TableHead>
                    <TableRow className='sentiments-cells-wrapper'>
                        <TableCell></TableCell>
                        <TableCell>{props.idiom.sentiment.username}</TableCell>
                        <TableCell>{props.idiom.sentiment.id}</TableCell>
                        <TableCell>{props.idiom.sentiment.average}</TableCell>
                    </TableRow>
                </TableHead>
                <TableBody>
                    
                </TableBody>
            </Table>
        </Paper>
    )
}

export default connect(stateToProps, dispatchToProps)(Sentiment)
  